import { request } from "@/api/http";
import type {
  CreateGamePayload,
  CreateVersionPayload,
  GameCategory,
  GameDetail,
  GameSearchParams,
  GameSearchResult,
  GameVersion,
  UpdateGameDisplayPayload
} from "@/types/game";

export function searchGames(params: GameSearchParams) {
  return request<GameSearchResult>({ url: "/v1/admin/games", method: "GET", params });
}

export function getGameDetail(gameId: number) {
  return request<GameDetail>({ url: `/v1/admin/games/${gameId}`, method: "GET" });
}

export function listGameCategories() {
  return request<GameCategory[]>({ url: "/v1/admin/games/categories", method: "GET" });
}

export function listGameVersions(gameId: number) {
  return request<GameVersion[]>({ url: `/v1/admin/games/${gameId}/versions`, method: "GET" });
}

export function createGame(payload: CreateGamePayload) {
  return request<GameDetail>({ url: "/v1/admin/games", method: "POST", data: payload });
}

export function updateGameDisplay(gameId: number, payload: UpdateGameDisplayPayload) {
  return request<void>({ url: `/v1/admin/games/${gameId}/display`, method: "PUT", data: payload });
}

export function updateGameSortOrder(gameId: number, sortOrder: number) {
  return request<void>({ url: `/v1/admin/games/${gameId}/sort-order`, method: "PUT", data: { sortOrder } });
}

export function updateGameIcon(gameId: number, iconUrl: string) {
  return request<void>({ url: `/v1/admin/games/${gameId}/icon`, method: "PUT", data: { iconUrl } });
}

export function updateGameCover(gameId: number, coverUrl: string) {
  return request<void>({ url: `/v1/admin/games/${gameId}/cover`, method: "PUT", data: { coverUrl } });
}

export function runGameLifecycleAction(gameId: number, action: "enable" | "disable" | "publish" | "offline") {
  return request<void>({ url: `/v1/admin/games/${gameId}/${action}`, method: "PUT" });
}

export function updateGameStatus(gameId: number, status: string) {
  return request<void>({ url: `/v1/admin/games/${gameId}/status`, method: "PUT", data: { status } });
}

export function createGameVersion(gameId: number, payload: CreateVersionPayload) {
  return request<GameVersion>({ url: `/v1/admin/games/${gameId}/versions`, method: "POST", data: payload });
}

export function publishGameVersion(gameId: number, versionId: number) {
  return request<GameVersion>({ url: `/v1/admin/games/${gameId}/versions/${versionId}/publish`, method: "PUT" });
}

export function switchGameVersion(gameId: number, versionId: number) {
  return request<void>({ url: `/v1/admin/games/${gameId}/version/switch`, method: "PUT", data: { versionId } });
}
