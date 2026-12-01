import type { Subject } from "./catalog";
import type { WeeklyPlan } from "./planner";
import { readOwned, writeOwned } from "./localStore";
import type { SessionSummary } from "./study";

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
  getDashboard(userId: string, subjects: Subject[], plan: WeeklyPlan | null): Promise<DashboardData>;
  recordSession(userId: string, summary: SessionSummary): Promise<void>;
  exportDashboard(data: DashboardData, format: "pdf" | "csv" | "json"): Promise<Blob>;
  exportSummaries(summaries: ActivitySummary[], format: "pdf" | "csv" | "json"): Promise<Blob>;
}

// HU32 aún no tiene endpoint: el tablero se calcula con las sesiones finalizadas,
// que se guardan en el navegador por usuario.
type RecordedSession = SessionSummary & { day: string };
const SESSIONS_KEY = "sesiones-registradas";
const WEEKDAY_LABELS = ["D", "L", "M", "X", "J", "V", "S"];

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

function nextDayKey(key: string) {
  const date = dateFromKey(key);
  date.setDate(date.getDate() + 1);
  return localKey(date);
}

function weekStartOffset() {
  return -((new Date().getDay() + 6) % 7);
}

function loadSessions(): RecordedSession[] {
  return readOwned<RecordedSession[]>(SESSIONS_KEY, []);
}

function average(values: number[]) {
  return values.length ? Math.round(values.reduce((sum, value) => sum + value, 0) / values.length) : null;
}

function concentrations(sessions: RecordedSession[]) {
  return sessions
    .map((session) => session.averageConcentration)
    .filter((value): value is number => value !== null && value !== undefined);
}

function sessionsBetween(sessions: RecordedSession[], from: string, to: string) {
  return sessions.filter((session) => session.day >= from && session.day <= to);
}

function streaks(sessions: RecordedSession[]) {
  const days = new Set(sessions.map((session) => session.day));
  let current = 0;
  let offset = days.has(dayKey(0)) ? 0 : -1;
  while (days.has(dayKey(offset))) {
    current += 1;
    offset -= 1;
  }
  let max = 0;
  let run = 0;
  let previous: string | null = null;
  [...days].sort().forEach((day) => {
    run = previous && nextDayKey(previous) === day ? run + 1 : 1;
    max = Math.max(max, run);
    previous = day;
  });
  return { current, max: Math.max(max, current) };
}

function insightFor(sessions: RecordedSession[]) {
  const concentration = average(concentrations(sessions));
  const pauses = sessions.reduce((sum, session) => sum + session.interruptions, 0);
  if (pauses > sessions.length * 2) return "Las pausas frecuentes redujeron tu concentración.";
  if (concentration !== null && concentration >= 75) return "Mantuviste una concentración alta y estable.";
  if (concentration !== null && concentration < 60) return "Prueba bloques más cortos para sostener la concentración.";
  return "Completaste tus bloques de estudio con un ritmo constante.";
}

function summaryOf(
  id: string,
  type: ActivitySummary["type"],
  dateLabel: string,
  periodStart: string,
  periodEnd: string,
  sessions: RecordedSession[],
): ActivitySummary {
  return {
    id,
    type,
    dateLabel,
    periodStart,
    periodEnd,
    minutes: sessions.reduce((sum, session) => sum + session.elapsedMinutes, 0),
    sessions: sessions.length,
    concentration: average(concentrations(sessions)) ?? 0,
    completedTopics: 0,
    insight: insightFor(sessions),
  };
}

function dailyLabel(offset: number, key: string) {
  if (offset === 0) return "Hoy";
  if (offset === -1) return "Ayer";
  return dateFromKey(key).toLocaleDateString("es", { weekday: "long", day: "numeric", month: "short" });
}

function buildSummaries(sessions: RecordedSession[]): ActivitySummary[] {
  const daily: ActivitySummary[] = [];
  for (let offset = 0; offset > -7; offset -= 1) {
    const key = dayKey(offset);
    const daySessions = sessionsBetween(sessions, key, key);
    if (daySessions.length) daily.push(summaryOf(`daily_${key}`, "daily", dailyLabel(offset, key), key, key, daySessions));
  }
  const thisWeekStart = dayKey(weekStartOffset());
  const lastWeekStart = dayKey(weekStartOffset() - 7);
  const lastWeekEnd = dayKey(weekStartOffset() - 1);
  const weekly = [
    { id: `weekly_${thisWeekStart}`, label: "Esta semana", from: thisWeekStart, to: dayKey(0) },
    { id: `weekly_${lastWeekStart}`, label: "Semana anterior", from: lastWeekStart, to: lastWeekEnd },
  ]
    .map((week) => ({ week, items: sessionsBetween(sessions, week.from, week.to) }))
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

function subjectMetrics(subjects: Subject[] | undefined): SubjectProgressMetric[] {
  const safeSubjects = Array.isArray(subjects) ? subjects : [];
  return safeSubjects.filter((subject) => subject && !subject.archived).map((subject) => {
    const topics = Array.isArray(subject.topics) ? subject.topics : [];
    const completed = topics.filter((topic) => topic.status === "Completado").length;
    const progress = topics.length ? Math.round((completed / topics.length) * 100) : 0;
    const overdue = topics.filter((topic) =>
      topic.status !== "Completado" && topic.dueDate && topic.dueDate < new Date().toISOString().slice(0, 10),
    ).length;
    return {
      subjectId: subject.id,
      name: subject.name,
      progress,
      overdue,
      critical: topics.length >= 2 && progress < 35,
    };
  });
}

function toCsv(rows: string[][]) {
  return rows.map((row) => row.map((cell) => `"${cell.replaceAll('"', '""')}"`).join(",")).join("\n");
}

export const analyticsGateway: AnalyticsGateway = {
  async getDashboard(_userId, subjects, plan) {
    const sessions = loadSessions();
    const weekly = Array.from({ length: 7 }, (_, index) => dayKey(index - 6))
      .map((key) => ({
        label: WEEKDAY_LABELS[dateFromKey(key).getDay()],
        value: average(concentrations(sessionsBetween(sessions, key, key))),
      }))
      .filter((point): point is ConcentrationPoint => point.value !== null);
    const monthly = Array.from({ length: 4 }, (_, index) => {
      const end = -7 * (3 - index);
      return {
        label: `S${index + 1}`,
        value: average(concentrations(sessionsBetween(sessions, dayKey(end - 6), dayKey(end)))),
      };
    }).filter((point): point is ConcentrationPoint => point.value !== null);
    const { current, max } = streaks(sessions);
    const planSessions = Array.isArray(plan?.sessions) ? plan.sessions : [];
    return {
      hasActivity: sessions.length > 0,
      concentrationWeekly: weekly,
      concentrationMonthly: monthly,
      subjects: subjectMetrics(subjects),
      plannedSessions: planSessions.length,
      completedSessions: planSessions.filter((session) => session.status === "Realizada").length,
      streakCurrent: current,
      streakMax: max,
      totalMinutesThisWeek: sessionsBetween(sessions, dayKey(weekStartOffset()), dayKey(0))
        .reduce((sum, session) => sum + session.elapsedMinutes, 0),
      activityDays: Array.from({ length: 7 }, (_, index) => {
        const key = dayKey(index - 6);
        const minutes = sessionsBetween(sessions, key, key).reduce((sum, session) => sum + session.elapsedMinutes, 0);
        return { date: key, hadActivity: minutes > 0 || sessions.some((session) => session.day === key), minutes };
      }),
      summaries: buildSummaries(sessions),
    };
  },
  async recordSession(_userId, summary) {
    writeOwned(SESSIONS_KEY, [...loadSessions(), { ...summary, day: dayKey(0) }]);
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
