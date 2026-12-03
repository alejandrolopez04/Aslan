import { getJson, patchJson, postJson, unwrap } from "./http";

export type ReviewStatus = "Programado" | "Pendiente de calificar" | "Completado";

export type Review = {
  id: string;
  subjectId: string;
  subjectName: string;
  topicId: string;
  topicName: string;
  dueDate: string;
  completedAt?: string;
  rating?: number;
  intervalDays: number;
  easeFactor: number;
  repetition: number;
  status: ReviewStatus;
};

// El backend programa el primer repaso al completar un tema (HU27) y cancela los pendientes
// al eliminarlo (HU18): el front solo consulta, califica o deja sin calificar.
export interface ReviewGateway {
  list(userId: string): Promise<Review[]>;
  rate(reviewId: string, rating: number): Promise<{ completed: Review; next: Review }>;
  leaveUnrated(reviewId: string): Promise<Review>;
}

type ApiReview = {
  id: string;
  materiaId: string;
  materia: string;
  temaId: string;
  tema: string;
  fechaProgramada: string;
  fechaRealizacion: string | null;
  calificacion: number | null;
  intervaloDias: number;
  factorFacilidad: number;
  repeticion: number;
  estado: "PROGRAMADO" | "PENDIENTE_CALIFICAR" | "COMPLETADO";
};

const STATUS: Record<ApiReview["estado"], ReviewStatus> = {
  PROGRAMADO: "Programado",
  PENDIENTE_CALIFICAR: "Pendiente de calificar",
  COMPLETADO: "Completado",
};

function toReview(review: ApiReview): Review {
  return {
    id: review.id,
    subjectId: review.materiaId,
    subjectName: review.materia,
    topicId: review.temaId,
    topicName: review.tema,
    dueDate: review.fechaProgramada,
    completedAt: review.fechaRealizacion ?? undefined,
    rating: review.calificacion ?? undefined,
    intervalDays: review.intervaloDias,
    easeFactor: review.factorFacilidad,
    repetition: review.repeticion,
    status: STATUS[review.estado],
  };
}

export const reviewGateway: ReviewGateway = {
  async list(_userId) {
    return unwrap(await getJson<ApiReview[]>("/api/repasos")).map(toReview);
  },
  async rate(reviewId, rating) {
    const result = unwrap(await postJson<{ completado: ApiReview; siguiente: ApiReview }>(
      `/api/repasos/${reviewId}/calificacion`,
      { calificacion: rating },
    ));
    return { completed: toReview(result.completado), next: toReview(result.siguiente) };
  },
  async leaveUnrated(reviewId) {
    return toReview(unwrap(await patchJson<ApiReview>(`/api/repasos/${reviewId}/sin-calificar`)));
  },
};
