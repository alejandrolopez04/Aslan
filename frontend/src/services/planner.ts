import { deleteJson, getJson, patchJson, postJson, unwrap, type ApiResult } from "./http";

export type PlanSessionStatus = "Propuesta" | "Programada" | "Realizada";
export type PlanSessionType = "Estudio" | "Repaso";

export type PlanSession = {
  id: string;
  subjectId: string;
  subjectName: string;
  topicId: string;
  topicName: string;
  date: string;
  time: string;
  duration: number;
  type: PlanSessionType;
  status: PlanSessionStatus;
};

export type WeeklyPlan = {
  id: string;
  weekStart: string;
  generatedAt: number;
  sessions: PlanSession[];
};

export type PlanSessionChange = Partial<Pick<PlanSession, "status" | "date" | "time">>;

// El backend genera el plan (y lo genera solo los lunes al consultarlo), integra los repasos
// de la semana y valida los cruces de horario. El front solo traduce y muestra.
export interface PlannerGateway {
  load(): Promise<WeeklyPlan | null>;
  generate(): Promise<WeeklyPlan>;
  updateSession(sessionId: string, change: PlanSessionChange): Promise<WeeklyPlan>;
  deleteSession(sessionId: string): Promise<WeeklyPlan | null>;
  clear(): Promise<void>;
  exportPlan(plan: WeeklyPlan, format: "pdf" | "csv"): Promise<Blob>;
}

type ApiPlanSession = {
  id: string;
  materiaId: string;
  materia: string;
  temaId: string;
  tema: string;
  fecha: string;
  hora: string;
  duracionMin: number;
  tipo: "ESTUDIO" | "REPASO";
  estado: "PROPUESTA" | "PROGRAMADA" | "REALIZADA";
};

type ApiPlan = { id: string; inicioSemana: string; generadoEn: string; sesiones: ApiPlanSession[] };

const TYPE: Record<ApiPlanSession["tipo"], PlanSessionType> = { ESTUDIO: "Estudio", REPASO: "Repaso" };
const STATUS: Record<ApiPlanSession["estado"], PlanSessionStatus> = {
  PROPUESTA: "Propuesta",
  PROGRAMADA: "Programada",
  REALIZADA: "Realizada",
};
const PLAN_PATH = "/api/planes/semana-actual";

function toPlan(plan: ApiPlan): WeeklyPlan {
  return {
    id: plan.id,
    weekStart: plan.inicioSemana,
    generatedAt: Date.parse(plan.generadoEn),
    sessions: plan.sesiones.map((session) => ({
      id: session.id,
      subjectId: session.materiaId,
      subjectName: session.materia,
      topicId: session.temaId,
      topicName: session.tema,
      date: session.fecha,
      time: session.hora,
      duration: session.duracionMin,
      type: TYPE[session.tipo],
      status: STATUS[session.estado],
    })),
  };
}

function optionalPlan(result: ApiResult<ApiPlan | null>) {
  const plan = unwrap(result);
  return plan ? toPlan(plan) : null;
}

function escapePdfText(value: string) {
  return value.normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/[()\\]/g, "\\$&");
}

function pdfFromLines(lines: string[]) {
  const stream = [
    "BT", "/F1 11 Tf", "45 795 Td",
    ...lines.slice(0, 38).flatMap((line, index) => [index ? "0 -18 Td" : "", `(${escapePdfText(line).slice(0, 100)}) Tj`]).filter(Boolean),
    "ET",
  ].join("\n");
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

export const plannerGateway: PlannerGateway = {
  async load() {
    return optionalPlan(await getJson<ApiPlan | null>(PLAN_PATH));
  },
  async generate() {
    return toPlan(unwrap(await postJson<ApiPlan>(PLAN_PATH)));
  },
  async updateSession(sessionId, change) {
    const status = change.status && (Object.keys(STATUS) as ApiPlanSession["estado"][])
      .find((key) => STATUS[key] === change.status);
    return toPlan(unwrap(await patchJson<ApiPlan>(`${PLAN_PATH}/sesiones/${sessionId}`, {
      estado: status ?? null,
      fecha: change.date ?? null,
      hora: change.time ?? null,
    })));
  },
  async deleteSession(sessionId) {
    return optionalPlan(await deleteJson<ApiPlan | null>(`${PLAN_PATH}/sesiones/${sessionId}`));
  },
  async clear() {
    unwrap(await deleteJson<void>(PLAN_PATH));
  },
  async exportPlan(plan, format) {
    if (format === "csv") {
      const rows = [
        ["Fecha", "Hora", "Materia", "Tema", "Tipo", "Duración", "Estado"],
        ...plan.sessions.map((session) => [
          session.date, session.time, session.subjectName, session.topicName,
          session.type, String(session.duration), session.status,
        ]),
      ];
      const csv = rows.map((row) => row.map((cell) => `"${cell.replaceAll('"', '""')}"`).join(",")).join("\n");
      return new Blob([csv], { type: "text/csv;charset=utf-8" });
    }
    const lines = ["Aslan - Plan semanal", `Semana del ${plan.weekStart}`, ""];
    plan.sessions.forEach((session) => lines.push(
      `${session.date} ${session.time} | ${session.subjectName} - ${session.topicName} | ${session.type} | ${session.duration} min | ${session.status}`,
    ));
    return new Blob([pdfFromLines(lines)], { type: "application/pdf" });
  },
};
