export type GameStatus = "DRAFT" | "ENABLED" | "DISABLED" | "OFFLINE";
export type VersionStatus = "DRAFT" | "PUBLISHED" | "ARCHIVED";

export interface GameBrief {
  gameId: number;
  gameCode: string;
  gameName: string;
  iconUrl?: string;
  coverUrl?: string;
  companionCount: number;
  avgPrice: number;
  hot: boolean;
  newGame: boolean;
  sortOrder: number;
  status: GameStatus | string;
  currentVersionId?: number;
}

export interface GameDetail extends GameBrief {
  description?: string;
  categoryIds: number[];
}

export interface GameCategory {
  categoryId: number;
  categoryCode: string;
  categoryName: string;
  iconUrl?: string;
  sortOrder: number;
  status: string;
}

export interface GameVersion {
  versionId: number;
  gameId: number;
  versionCode: string;
  versionName: string;
  status: VersionStatus | string;
  publishedAt?: string;
}

export interface GameSearchParams {
  gameId?: string | number;
  gameCode?: string;
  gameName?: string;
  status?: string;
  hot?: boolean;
  newGame?: boolean;
  page: number;
  size: number;
}

export interface GameSearchResult {
  total: number;
  items: GameBrief[];
}

export interface CreateGamePayload {
  gameCode: string;
  gameName: string;
}

export interface UpdateGameDisplayPayload {
  gameName: string;
  description: string;
  hot: boolean;
  newGame: boolean;
}

export interface CreateVersionPayload {
  versionCode: string;
  versionName: string;
}
