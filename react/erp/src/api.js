import { MOCK_UPLOAD_RESULTS } from './mockUploadResults.js';

// true로 바꾸면 Spring 서버로 실제 업로드합니다. (같은 출처이거나 CORS 허용 필요)
export const USE_API = true;

// 파일 종류별 엔드포인트와 multipart 파라미터 이름. 컨트롤러의 @PostMapping / @RequestParam에 맞춰 주세요.
export const KINDS = [
  { key: 'shop', label: '사업장', file: 'shops.csv', url: '/api/upload/shops', param: 'shop',
    cols: 'shop_id, shop_name, reg_date' },
  { key: 'sales', label: '판매', file: 'sales.csv', url: '/api/upload/sales', param: 'sales',
    cols: 'transaction_id, sold_at, shop_id, gross_amount' },
  { key: 'settle', label: '정산', file: 'settlement.csv', url: '/api/upload/settlement', param: 'settlement',
    cols: 'shop_id, sales_id, settled_at, amount' },
  { key: 'recovery', label: '추가 정산', file: 'settlement-recovery.csv', url: '/api/upload/settlement-recovery',
    param: 'settlement-recovery', cols: 'shop_id, sales_id, settled_at, amount' },
];

// 서버 응답은 컨트롤러마다 키 이름이 조금 달라서(accepted-rows / accepted-count) 한 모양으로 맞춥니다.
// 반환: { accepted: 숫자, rejected: [{ row, reason, value }] }
function normalize(json) {
  const accepted = json['accepted-rows'] ?? json['accepted-count'] ?? (json.accepted || []).length;
  const rejected = (json.rejected || []).map(r => ({ row: Number(r.row), reason: r.reason, value: r.value ?? null }));
  return { accepted, rejected };
}

export async function uploadCsv(kindKey, file) {
  const kind = KINDS.find(k => k.key === kindKey);
  if (!USE_API || !file) {
    await new Promise(r => setTimeout(r, 700));
    const m = MOCK_UPLOAD_RESULTS[kindKey];
    return { accepted: m.accepted, rejected: m.rejected.map(([row, reason, value]) => ({ row, reason, value })) };
  }
  const body = new FormData();
  body.append(kind.param, file);
  const res = await fetch(kind.url, { method: 'POST', body });
  if (!res.ok) throw new Error(`업로드 실패 (${res.status})`);
  return normalize(await res.json());
}

export function mockResult(kindKey) {
  const m = MOCK_UPLOAD_RESULTS[kindKey];
  return { accepted: m.accepted, rejected: m.rejected.map(([row, reason, value]) => ({ row, reason, value })) };
}

export async function fetchMonths() {
  const res = await fetch('/api/months');
  return res.json();
}

export async function fetchShops(month) {
  const res = await fetch(`/api/shop?month=${month}`);
  return res.json();
}
export async function fetchSales(month) {
  const res = await fetch(`/api/sales?month=${month}`);
  return res.json();
}
