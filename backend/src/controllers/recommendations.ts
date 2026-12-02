import type { Response } from 'express';
import { MAX_STORE_ITEMS_PER_GAP, REQUIRED_CLOSET_CATEGORIES } from '../config/constants.js';
import { getUserId, type AuthedRequest } from '../middleware/middleware.js';
import { ClothingItem, type ClothingItemDocument, type ClothingItemResponse } from '../models/clothingItem.js';
import { getCatalogService, type CatalogItem, type CatalogSearch } from '../services/catalog.js';
import { analyzeClosetGaps, type ClosetGap, type GapKind } from '../services/closetGaps.js';
import { toClothingItemResponsesWithImages } from '../services/clothingImages.js';
import { validateRecommendationQuery, type RecommendationQuery } from '../validation/recommendations.js';

export interface StoreItem extends CatalogItem {
  reason: string;
  pairsWith: ClothingItemResponse[];
}

export interface GapResponse {
  reason: string;
  kind: GapKind;
  pairsWith: ClothingItemResponse[];
}

const MISSING_BASICS_ERROR = 'Add at least one top and one bottom to your closet to get recommendations';

function toCatalogSearch(gap: ClosetGap, query: RecommendationQuery): CatalogSearch {
  const { category, color, style } = gap;
  return { category, color, style, ...query };
}

async function loadPairedItems(gaps: ClosetGap[], closet: ClothingItemDocument[]): Promise<Map<string, ClothingItemResponse>> {
  const pairedIds = new Set(gaps.flatMap((gap) => gap.pairsWith));
  const paired = closet.filter((item) => pairedIds.has(item._id.toString()));
  const responses = await toClothingItemResponsesWithImages(paired);
  return new Map(responses.map((item) => [item.id, item]));
}

// Two gaps' searches can return the same product, and the Shop screen should list it once.
// Each gap keeps a few items, so one gap's search doesn't crowd out the others.
function pickStoreItems(items: StoreItem[]): StoreItem[] {
  const seenLinks = new Set<string>();
  const keptPerGap = new Map<string, number>();
  return items.filter(({ link, reason }) => {
    const kept = keptPerGap.get(reason) ?? 0;
    if (seenLinks.has(link) || kept >= MAX_STORE_ITEMS_PER_GAP) {
      return false;
    }
    seenLinks.add(link);
    keptPerGap.set(reason, kept + 1);
    return true;
  });
}

// GET /recommendations?country=&department=
export async function getRecommendations(req: AuthedRequest, res: Response) {
  const query = validateRecommendationQuery(req.query);
  if (!query.ok) {
    return res.status(400).json({ error: query.error });
  }
  // Clothes in the wash bin are still in the closet, so they count. Newest first, like the closet
  // screen, so the same closet always gets the same pairings.
  const closet = await ClothingItem.find({ owner: getUserId(req), isArchived: false }).sort({ createdAt: -1, _id: -1 });
  const missing = REQUIRED_CLOSET_CATEGORIES.filter((category) => !closet.some((item) => item.category === category));
  if (missing.length > 0) {
    return res.status(400).json({ error: MISSING_BASICS_ERROR, missing });
  }

  const gaps = analyzeClosetGaps(
    closet.map(({ _id, category, color, style }) => ({ id: _id.toString(), category, color, style }))
  );
  const catalog = getCatalogService();
  const searches = await Promise.all(
    gaps.map(async (gap) => ({ gap, found: await catalog.search(toCatalogSearch(gap, query.value)) }))
  );
  const pairedItems = await loadPairedItems(gaps, closet);
  // Every paired id comes from the closet, so the filter only narrows the type.
  const pairsWith = (gap: ClosetGap) =>
    gap.pairsWith.map((id) => pairedItems.get(id)).filter((paired): paired is ClothingItemResponse => paired !== undefined);
  const gapResponses: GapResponse[] = gaps.map((gap) => ({ reason: gap.reason, kind: gap.kind, pairsWith: pairsWith(gap) }));
  const items = searches.flatMap(({ gap, found }) =>
    found.map((item) => ({ ...item, reason: gap.reason, pairsWith: pairsWith(gap) }))
  );
  res.json({ gaps: gapResponses, items: pickStoreItems(items) });
}
