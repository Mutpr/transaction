// 화면 시안용 샘플 판매·정산 데이터입니다. 실제로는 미정산 조회 API 응답으로 바꿔 끼우면 됩니다.
// init: 최초 정산 금액, add: 추가 정산 금액
export const MONTHS = [
  { value: '2026-11', label: '2026년 11월' },
  { value: '2026-10', label: '2026년 10월' },
];

export const SHOPS = ['SHOP-0001', 'SHOP-0002'];

export const SALES = {
  '2026-11': [
    { shop: 'SHOP-0001', id: 'SALE-0005', date: '2026-11-20', amt: 5000, init: 5000, add: 0 },
    { shop: 'SHOP-0001', id: 'SALE-0006', date: '2026-11-21', amt: 6500, init: 6500, add: 0 },
    { shop: 'SHOP-0001', id: 'SALE-0007', date: '2026-11-22', amt: 7000, init: 2000, add: 1000 },
    { shop: 'SHOP-0002', id: 'SALE-0008', date: '2026-11-23', amt: 12000, init: 12000, add: 0 },
    { shop: 'SHOP-0002', id: 'SALE-0009', date: '2026-11-25', amt: 8000, init: 5000, add: 3000 },
  ],
  '2026-10': [
    { shop: 'SHOP-0001', id: 'SALE-0001', date: '2026-10-08', amt: 9000, init: 4000, add: 2000 },
    { shop: 'SHOP-0001', id: 'SALE-0002', date: '2026-10-15', amt: 3000, init: 3000, add: 0 },
    { shop: 'SHOP-0002', id: 'SALE-0003', date: '2026-10-17', amt: 10000, init: 6000, add: 1500 },
    { shop: 'SHOP-0002', id: 'SALE-0004', date: '2026-10-29', amt: 4500, init: 4500, add: 0 },
  ],
};
