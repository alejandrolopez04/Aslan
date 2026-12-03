import { getJson, unwrap } from "./http";

export type ConcentrationPoint = { label: string; value: number };
export type SubjectProgressMetric = {
  subjectId: string;
  name: string;
  progress: number;
  overdue: number;
  critical: boolean;
};

export type ActivitySummary = {
  id: string;
  type: "daily" | "weekly";
  dateLabel: string;
  periodStart: string;
  periodEnd: string;
  minutes: number;
  sessions: number;
  concentration: number;
  completedTopics: number;
  insight: string;
};

export type ActivityDay = {
  date: string;
  hadActivity: boolean;
  minutes: number;
};

export type DashboardData = {
  hasActivity: boolean;
  concentrationWeekly: ConcentrationPoint[];
  concentrationMonthly: ConcentrationPoint[];
  subjects: SubjectProgressMetric[];
  plannedSessions: number;
  completedSessions: number;
  streakCurrent: number;
  streakMax: number;
  totalMinutesThisWeek: number;
  activityDays: ActivityDay[];
  summaries: ActivitySummary[];
};

export interface AnalyticsGateway {
  getDashboard(userId: string): Promise<DashboardData>;
  exportDashboard(data: DashboardData, format: "pdf" | "csv" | "json"): Promise<Blob>;
  exportSummaries(summaries: ActivitySummary[], format: "pdf" | "csv" | "json"): Promise<Blob>;
}

type ApiPoint = { etiqueta: string; valor: number };
type ApiDay = { fecha: string; minutos: number; sesiones: number; pausas: number; concentracion: number | null };
type ApiDashboard = {
  hayActividad: boolean;
  concentracionSemanal: ApiPoint[];
  concentracionMensual: ApiPoint[];
  materias: Array<{ materiaId: string; nombre: string; progreso: number; vencidos: number; critica: boolean }>;
  sesionesPlanificadas: number;
  sesionesRealizadas: number;
  rachaActual: number;
  rachaMaxima: number;
  minutosSemana: number;
  actividad: ApiDay[];
};

const DAYS_SHOWN = 7;

function localKey(date: Date) {
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${date.getFullYear()}-${month}-${day}`;
}

function dateFromKey(key: string) {
  return new Date(`${key}T12:00:00`);
}

function dayKey(offset: number) {
  const date = new Date();
  date.setDate(date.getDate() + offset);
  return localKey(date);
}

function weekStartOffset() {
  return -((new Date().getDay() + 6) % 7);
}

function toPoint(point: ApiPoint): ConcentrationPoint {
  return { label: point.etiqueta, value: point.valor };
}

function daysBetween(days: ApiDay[], from: string, to: string) {
  return days.filter((day) => day.sesiones > 0 && day.fecha >= from && day.fecha <= to);
}

function weightedConcentration(days: ApiDay[]) {
  const measured = days.filter((day) => day.concentracion !== null);
  const sessions = measured.reduce((sum, day) => sum + day.sesiones, 0);
  if (!sessions) return 0;
  return Math.round(measured.reduce((sum, day) => sum + (day.concentracion ?? 0) * day.sesiones, 0) / sessions);
}

function insightFor(days: ApiDay[]) {
  const sessions = days.reduce((sum, day) => sum + day.sesiones, 0);
  const pauses = days.reduce((sum, day) => sum + day.pausas, 0);
  const concentration = weightedConcentration(days);
  if (pauses > sessions * 2) return "Las pausas frecuentes redujeron tu concentración.";
  if (concentration >= 75) return "Mantuviste una concentración alta y estable.";
  if (concentration < 60) return "Prueba bloques más cortos para sostener la concentración.";
  return "Completaste tus bloques de estudio con un ritmo constante.";
}

function summaryOf(
  id: string,
  type: ActivitySummary["type"],
  dateLabel: string,
  periodStart: string,
  periodEnd: string,
  days: ApiDay[],
): ActivitySummary {
  return {
    id,
    type,
    dateLabel,
    periodStart,
    periodEnd,
    minutes: days.reduce((sum, day) => sum + day.minutos, 0),
    sessions: days.reduce((sum, day) => sum + day.sesiones, 0),
    concentration: weightedConcentration(days),
    completedTopics: 0,
    insight: insightFor(days),
  };
}

function dailyLabel(offset: number, key: string) {
  if (offset === 0) return "Hoy";
  if (offset === -1) return "Ayer";
  return dateFromKey(key).toLocaleDateString("es", { weekday: "long", day: "numeric", month: "short" });
}

function buildSummaries(days: ApiDay[]): ActivitySummary[] {
  const daily: ActivitySummary[] = [];
  for (let offset = 0; offset > -DAYS_SHOWN; offset -= 1) {
    const key = dayKey(offset);
    const dayItems = daysBetween(days, key, key);
    if (dayItems.length) daily.push(summaryOf(`daily_${key}`, "daily", dailyLabel(offset, key), key, key, dayItems));
  }
  const thisWeekStart = dayKey(weekStartOffset());
  const lastWeekStart = dayKey(weekStartOffset() - 7);
  const lastWeekEnd = dayKey(weekStartOffset() - 1);
  const weekly = [
    { id: `weekly_${thisWeekStart}`, label: "Esta semana", from: thisWeekStart, to: dayKey(0) },
    { id: `weekly_${lastWeekStart}`, label: "Semana anterior", from: lastWeekStart, to: lastWeekEnd },
  ]
    .map((week) => ({ week, items: daysBetween(days, week.from, week.to) }))
    .filter(({ items }) => items.length)
    .map(({ week, items }) => summaryOf(week.id, "weekly", week.label, week.from, week.to, items));
  return [...daily, ...weekly];
}

function escapePdfText(value: string) {
  return value.normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/[()\\]/g, "\\$&");
}

function pdfFromLines(lines: string[]) {
  const stream = ["BT", "/F1 11 Tf", "45 795 Td",
    ...lines.slice(0, 38).flatMap((line, index) => [index ? "0 -18 Td" : "", `(${escapePdfText(line).slice(0, 100)}) Tj`]).filter(Boolean), "ET"].join("\n");
  const objects = [
    "<< /Type /Catalog /Pages 2 0 R >>",
    "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842] /Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>",
    `<< /Length ${stream.length} >>\nstream\n${stream}\nendstream`,
    "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
  ];
  let pdf = "%PDF-1.4\n";
  const offsets = [0];
  objects.forEach((object, index) => {
    offsets.push(pdf.length);
    pdf += `${index + 1} 0 obj\n${object}\nendobj\n`;
  });
  const xref = pdf.length;
  pdf += `xref\n0 ${objects.length + 1}\n0000000000 65535 f \n`;
  pdf += offsets.slice(1).map((offset) => `${String(offset).padStart(10, "0")} 00000 n \n`).join("");
  return `${pdf}trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\nstartxref\n${xref}\n%%EOF`;
}

function toCsv(rows: string[][]) {
  return rows.map((row) => row.map((cell) => `"${cell.replaceAll('"', '""')}"`).join(",")).join("\n");
}

export const analyticsGateway: AnalyticsGateway = {
  async getDashboard(_userId) {
    const api = unwrap(await getJson<ApiDashboard>("/api/tablero"));
    return {
      hasActivity: api.hayActividad,
      concentrationWeekly: api.concentracionSemanal.map(toPoint),
      concentrationMonthly: api.concentracionMensual.map(toPoint),
      subjects: api.materias.map((subject) => ({
        subjectId: subject.materiaId,
        name: subject.nombre,
        progress: subject.progreso,
        overdue: subject.vencidos,
        critical: subject.critica,
      })),
      plannedSessions: api.sesionesPlanificadas,
      completedSessions: api.sesionesRealizadas,
      streakCurrent: api.rachaActual,
      streakMax: api.rachaMaxima,
      totalMinutesThisWeek: api.minutosSemana,
      activityDays: api.actividad.slice(-DAYS_SHOWN).map((day) => ({
        date: day.fecha,
        hadActivity: day.sesiones > 0,
        minutes: day.minutos,
      })),
      summaries: buildSummaries(api.actividad),
    };
  },
  async exportDashboard(data, format) {
    if (format === "json") return new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
    const rows = [
      ["Métrica", "Valor"],
      ["Racha actual", String(data.streakCurrent)],
      ["Racha máxima", String(data.streakMax)],
      ["Minutos esta semana", String(data.totalMinutesThisWeek)],
      ["Sesiones planificadas", String(data.plannedSessions)],
      ["Sesiones realizadas", String(data.completedSessions)],
      ...data.subjects.map((subject) => [`Progreso ${subject.name}`, `${subject.progress}%`]),
    ];
    if (format === "csv") return new Blob([toCsv(rows)], { type: "text/csv;charset=utf-8" });
    return new Blob([pdfFromLines(["Aslan - Tablero de rendimiento", "", ...rows.map((row) => row.join(": "))])], { type: "application/pdf" });
  },
  async exportSummaries(summaries, format) {
    if (format === "json") return new Blob([JSON.stringify(summaries, null, 2)], { type: "application/json" });
    const rows = [
      ["Periodo", "Tipo", "Minutos", "Sesiones", "Concentración", "Temas completados", "Análisis"],
      ...summaries.map((summary) => [
        summary.dateLabel, summary.type, String(summary.minutes), String(summary.sessions),
        `${summary.concentration}%`, String(summary.completedTopics), summary.insight,
      ]),
    ];
    if (format === "csv") return new Blob([toCsv(rows)], { type: "text/csv;charset=utf-8" });
    return new Blob([pdfFromLines(["Aslan - Resumenes de actividad", "", ...rows.slice(1).map((row) => row.join(" | "))])], { type: "application/pdf" });
  },
};
