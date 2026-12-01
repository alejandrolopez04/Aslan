import { readOwned, writeOwned } from "./localStore";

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

export interface ReviewGateway {
  list(userId: string): Promise<Review[]>;
  scheduleInitial(input: Pick<Review, "subjectId" | "subjectName" | "topicId" | "topicName">): Promise<Review>;
  scheduleInitialMany(inputs: Array<Pick<Review, "subjectId" | "subjectName" | "topicId" | "topicName">>): Promise<Review[]>;
  rate(reviewId: string, rating: number): Promise<{ completed: Review; next: Review }>;
  leaveUnrated(reviewId: string): Promise<Review>;
  hasHistory(topicId: string): Promise<boolean>;
  cancelPending(topicIds: string[]): Promise<number>;
}

function dateAfter(days: number) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return date.toISOString().slice(0, 10);
}

// HU27 y HU30 aún no tienen endpoint: los repasos se guardan en el navegador por usuario.
const REVIEWS_KEY = "repasos";
let reviews: Review[] = [];

function load() {
  reviews = readOwned<Review[]>(REVIEWS_KEY, []);
  return reviews;
}

function persist() {
  writeOwned(REVIEWS_KEY, reviews);
}

function initialReview(input: Pick<Review, "subjectId" | "subjectName" | "topicId" | "topicName">): Review {
  return {
    ...input,
    id: crypto.randomUUID(),
    dueDate: dateAfter(1),
    intervalDays: 1,
    easeFactor: 2.5,
    repetition: 1,
    status: "Programado",
  };
}

export const reviewGateway: ReviewGateway = {
  async list(_userId) {
    return structuredClone(load());
  },
  async scheduleInitial(input) {
    const review = initialReview(input);
    load().push(review);
    persist();
    return structuredClone(review);
  },
  async scheduleInitialMany(inputs) {
    const scheduled = inputs.map(initialReview);
    load().push(...scheduled);
    persist();
    return structuredClone(scheduled);
  },
  async rate(reviewId, rating) {
    const current = load().find((review) => review.id === reviewId);
    if (!current) throw new Error("REVIEW_NOT_FOUND");
    const quality = Math.max(1, Math.min(5, rating));
    const nextEase = Math.max(
      1.3,
      current.easeFactor + 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02),
    );
    const nextInterval = quality <= 2
      ? 1
      : current.repetition <= 1
        ? 6
        : Math.max(1, Math.round(current.intervalDays * nextEase));

    current.status = "Completado";
    current.rating = quality;
    current.completedAt = new Date().toISOString().slice(0, 10);
    const next: Review = {
      id: crypto.randomUUID(),
      subjectId: current.subjectId,
      subjectName: current.subjectName,
      topicId: current.topicId,
      topicName: current.topicName,
      dueDate: dateAfter(nextInterval),
      intervalDays: nextInterval,
      easeFactor: Number(nextEase.toFixed(2)),
      repetition: quality <= 2 ? 1 : current.repetition + 1,
      status: "Programado",
    };
    reviews.push(next);
    persist();
    return { completed: structuredClone(current), next: structuredClone(next) };
  },
  async leaveUnrated(reviewId) {
    const review = load().find((item) => item.id === reviewId);
    if (!review) throw new Error("REVIEW_NOT_FOUND");
    review.status = "Pendiente de calificar";
    persist();
    return structuredClone(review);
  },
  async hasHistory(topicId) {
    return load().some((review) => review.topicId === topicId);
  },
  async cancelPending(topicIds) {
    const removed = new Set(topicIds);
    const before = load().length;
    reviews = reviews.filter((review) => review.status === "Completado" || !removed.has(review.topicId));
    persist();
    return before - reviews.length;
  },
};
