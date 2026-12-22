import { useEffect, useMemo, useRef, useState } from 'react';
import './App.css';
import { KINDS, uploadCsv, fetchShops, fetchMonths, fetchSales } from './api.js';

const won = n => n.toLocaleString('ko-KR') + '원';
const pct = (a, b) => (b ? Math.round((a / b) * 100) : 0);
// 소수 첫째 자리까지 (1% 미만 잔액이 0%·1%로 뭉개지지 않게)
const pct1 = (a, b) => (b ? Math.round((a / b) * 1000) / 10 : 0);
const monthNo = v => (v ? Number(v.slice(5)) : '');


// 거부 사유를 한눈에 보이도록 묶는 분류 (사유 문구로 판단)
const CATS = [
  { key: 'missing', label: '필수 값 누락', color: '#d08a2e', test: r => /누락|공란/.test(r) },
  { key: 'format', label: '형식 오류', color: '#891717', test: r => /형식|유효하지|데이터 오류/.test(r) },
  { key: 'ref', label: '없는 데이터 참조', color: '#556eb1', test: r => r.startsWith('없는') || r.includes('내역 없는') },
  { key: 'dup', label: '중복', color: '#7a5aa8', test: r => /중복|이미 존재/.test(r) },
  { key: 'rule', label: '금액 규칙 위반', color: '#2f7d7a', test: () => true },
];
const catOf = reason => CATS.find(c => c.test(reason)).key;

/* ---------------- 상단: 조회 월 전체 요약 ---------------- */
function SummaryHeader({ month, onMonth, months, sales }) {
  const amt = sales.reduce((a, s) => a + s.amt, 0);
  const init = sales.reduce((a, s) => a + s.init, 0);
  const add = sales.reduce((a, s) => a + s.add, 0);
  const open = sales.filter(s => s.amt - s.init - s.add > 0);
  const rest = amt - init - add;
  const settleCount = sales.filter(s => s.init > 0).length + sales.filter(s => s.add > 0).length;
  const m = monthNo(month);
  const year = month.slice(0, 4);
  const years = [...new Set(months.map(x => x.value.slice(0, 4)))];
  return (
    <header className="top band">
      <div className="wrap">
        <div className="head">
          <div>
            <h1>{!sales.length ? '조회할 판매 데이터가 없어요' : open.length ? `${year}년 ${m}월 미정산 ${open.length}건, 잔액 ${won(rest)}` : `${year}년 ${m}월 미정산 0건, 모두 정산됐어요`}</h1>
            <p>
              {!sales.length
                ? '사업장 → 판매 → 정산 → 추가 정산 CSV를 순서대로 올리면 월별 정산 현황이 표시돼요.'
                : open.length
                ? `전체 사업장 판매 ${sales.length}건 중 ${open.length}건이 아직 다 정산되지 않았어요.`
                : `판매 ${won(amt)}과 정산 ${won(init + add)}이 같아요.`}
            </p>
          </div>
          <div style={{ display: 'flex', gap: 8 }}>
            <label className="pick">
              조회 연도
              <select value={year} onChange={e => onMonth(months.find(x => x.value.startsWith(e.target.value)).value)}>
                {years.map(y => <option key={y} value={y}>{y}년</option>)}
              </select>
            </label>
            <label className="pick">
              조회 월
              <select value={month} onChange={e => onMonth(e.target.value)}>
                {months.filter(x => x.value.startsWith(year)).map(x => <option key={x.value} value={x.value}>{monthNo(x.value)}월</option>)}
              </select>
            </label>
          </div>
        </div>
        <div className="kpis">
          <div className="kpi"><span>판매 합계</span><b className="num">{won(amt)}</b><small>{sales.length}건</small></div>
          <div className="kpi"><span>정산 합계</span><b className="num">{won(init + add)}</b><small>최초 {won(init)} · 추가 {won(add)} · {settleCount}건</small></div>
          <div className={'kpi' + (rest ? ' alert' : '')}><span>미정산 잔액</span><b className="num">{won(rest)}</b><small>{open.length}건</small></div>
        </div>
      </div>
    </header>
  );
}

/* ---------------- 거래 하나의 잔액 단계 ---------------- */
// 선택한 단계까지 누적해서 하나의 막대로 보여줌
// 0 거래대금: 0% / 1 최초 정산: 최초 / 2 추가 정산: 최초+추가 / 3 남은 거래대금: 최초+추가+잔액(빨강)
function Meter({ sale, stage }) {
  const rest = sale.amt - sale.init - sale.add;
  const init = stage >= 1 ? sale.init : 0;
  const add = stage >= 2 ? sale.add : 0;
  const restShown = stage >= 3 ? rest : 0;
  const label = stage === 3 && rest > 0 ? `잔액 ${pct1(rest, sale.amt)}%` : `${pct(init + add, sale.amt)}%`;
  return (
    <div className="total-meter">
      <b className={'num' + (restShown > 0 ? ' neg' : '')}>{label}</b>
      <span className="meter" aria-hidden="true">
        <i className="init" style={{ width: `${pct(init, sale.amt)}%` }} />
        <i className="add" style={{ width: `${pct(add, sale.amt)}%` }} />
        <i className="restbar" style={{ width: `${pct(restShown, sale.amt)}%` }} />
      </span>
    </div>
  );
}

function BalanceStepper({ sale, shop, onShop, shops, stage, onStage }) {
  const cards = sale && [
    {
      name: '거래대금',
      value: won(sale.amt),
      cls: '',
      desc: `${sale.id} · ${sale.date}`,
    },
    {
      name: '최초 정산',
      value: won(sale.init),
      cls: '',
      desc: `거래대금 ${won(sale.amt)} 중 ${pct(sale.init, sale.amt)}% 정산`,
    },
    {
      name: '추가 정산',
      value: `+${won(sale.add)}`,
      cls: '',
      desc: `추가 정산 후 잔액 ${won(sale.amt - sale.init - sale.add)}`,
    },
    {
      name: '남은 거래대금',
      value: won(sale.amt - sale.init - sale.add),
      cls: sale.amt - sale.init - sale.add ? 'rest' : 'zero',
      desc: `${won(sale.amt)} − 최초 ${won(sale.init)} − 추가 ${won(sale.add)}`,
    },
  ];

  return (
    <section className="steps band" aria-labelledby="steps-h">
      <div className="wrap">
        <div className="steps-head">
          <div>
            <h1 id="steps-h">{sale ? `${sale.id} 의 잔여 거래대금` : '잔여 거래대금'}</h1>
            <p className="lede">해당 단계를 누르면 아래 미정산 목록이 그 시점 기준으로 바뀌어 보입니다.</p>
          </div>
          <label className="pick">
            사업장
            <select value={shop} onChange={e => onShop(e.target.value)}>
              {shops.map(s => <option key={s}>{s}</option>)}
            </select>
          </label>
        </div>
        {sale ? (
          <>
          <div className="track">
            {cards.map((c, i) => (
              <button key={c.name} type="button" className="stage" aria-pressed={i === stage} onClick={() => onStage(i)}>
                <span className="t">{i + 1}단계 · <b>{c.name}</b></span>
                <span className={`v num ${c.cls}`}>{c.value}</span>
                <span className="d">{c.desc}</span>
              </button>
            ))}
          </div>
          <Meter sale={sale} stage={stage} />
          </>
        ) : (
            <p className="none">{shop ? `이 달에는 ${shop}의 판매가 없어요.` : '판매 CSV를 올리면 판매 1건의 정산 흐름이 여기에 표시돼요.'}</p>
        )}
      </div>
    </section>
  );
}

/* ---------------- CSV 업로드 ---------------- */
function UploadPanel({ kind, onKind, file, onFile, result, uploading, onUpload, onShowFailures }) {
  const [over, setOver] = useState(false);
  const input = useRef(null);
  const k = KINDS.find(x => x.key === kind);
  const fail = result ? result.rejected.length : 0;

  return (
    <section className="panel" aria-labelledby="up-h">
      <h2 id="up-h">CSV 업로드</h2>
      <p className="lede">사업장 → 판매 → 정산 → 추가 정산 순서로 올려요.</p>
      <div className="seg" role="group" aria-label="파일 종류">
        {KINDS.map(x => (
          <button key={x.key} type="button" aria-pressed={x.key === kind} onClick={() => onKind(x.key)}>{x.label}</button>
        ))}
      </div>
      <label
        className={'drop' + (over ? ' over' : '')}
        onDragOver={e => { e.preventDefault(); setOver(true); }}
        onDragLeave={() => setOver(false)}
        onDrop={e => { e.preventDefault(); setOver(false); const f = e.dataTransfer.files[0]; if (f) onFile(f); }}
      >
        <b>CSV 파일을 끌어 놓거나 눌러서 선택</b>
        <span className="file">{file ? file.name : k.file}</span>
        <span>UTF-8, 첫 줄은 헤더</span>
        <input ref={input} type="file" accept=".csv,text/csv" hidden onChange={e => { const f = e.target.files[0]; if (f) onFile(f); e.target.value = ''; }} />
      </label>
      <p className="cols">필요한 열 <code>{k.cols}</code></p>
      <button className="go" type="button" disabled={uploading} onClick={onUpload}>{uploading ? '업로드 중…' : '업로드'}</button>

      <div className="result" aria-live="polite">
        {uploading ? (
          <div className="msg">파일을 보내는 중이에요.</div>
        ) : result ? (
          <>
            <div className="bar">
              <div className="ok"><span>성공</span><b className="num">{result.accepted.toLocaleString('ko-KR')}</b></div>
              <div className={fail ? 'bad' : ''}><span>실패</span><b className="num">{fail.toLocaleString('ko-KR')}</b></div>
            </div>
          </>
        ) : (
          <div className="msg">아직 올린 파일이 없어요.</div>
        )}
      </div>
    </section>
  );
}

/* ---------------- 성공: 미정산 표 ---------------- */
function OpenTable({ rows, stage, focusId }) {
  if (!rows.length) return <div className="done"><b>조회할 판매가 없어요</b>사업장·판매 CSV를 올리면 여기에 미정산 거래가 표시돼요.</div>;
  const open = rows.filter(r => r.rest > 0);
  if (!open.length) return <div className="done"><b>미정산 0건</b>이 시점에는 이 사업장 판매가 모두 정산됐어요.</div>;
  const sum = key => open.reduce((a, r) => a + r[key], 0);
  return (
    <div className="scroll">
      <table className="open">
        <thead>
          <tr><th>거래 ID</th><th>판매일</th><th>판매액</th><th>최초 정산</th><th>추가 정산</th><th>잔액</th></tr>
        </thead>
        <tbody>
          {open.map(r => (
            <tr key={r.id} className={r.id === focusId ? 'focus' : ''}>
              <td>{r.id}</td><td>{r.date}</td>
              <td className="num">{won(r.amt)}</td>
              <td className="num">{won(r.init)}</td>
              <td className={'num' + (stage <= 1 ? ' dim' : '')}>{stage <= 1 ? '—' : won(r.add)}</td>
              <td className="num rest">{won(r.rest)}</td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <td colSpan="2">합계 {open.length}건</td>
            <td className="num">{won(sum('amt'))}</td>
            <td className="num">{won(sum('init'))}</td>
            <td className="num">{stage <= 1 ? '—' : won(sum('add'))}</td>
            <td className="num rest">{won(sum('rest'))}</td>
          </tr>
        </tfoot>
      </table>
    </div>
  );
}

/* ---------------- 요청 실패: rejected 목록 요약 ---------------- */
function RejectedSummary({ kind, result }) {
  const k = KINDS.find(x => x.key === kind);
  const groups = useMemo(() => {
    const byReason = new Map();
    for (const r of result.rejected) {
      if (!byReason.has(r.reason)) byReason.set(r.reason, []);
      byReason.get(r.reason).push(r);
    }
    return CATS.map(c => {
      const reasons = [...byReason].filter(([reason]) => catOf(reason) === c.key)
        .map(([reason, rows]) => ({ reason, rows }))
        .sort((a, b) => b.rows.length - a.rows.length);
      return { ...c, reasons, count: reasons.reduce((a, x) => a + x.rows.length, 0) };
    }).filter(g => g.count);
  }, [result]);

  const total = result.rejected.length;
  if (!total) return <div className="done"><b>실패 0행</b>{k.label} 파일의 모든 행이 적재됐어요.</div>;
  const max = Math.max(...groups.flatMap(g => g.reasons.map(r => r.rows.length)));

  return (
    <div>
      <div className="rej-top">
        <b className="num">{total.toLocaleString('ko-KR')}행</b>
        <span>{k.label} CSV 실패 · 성공 {result.accepted.toLocaleString('ko-KR')}행</span>
        <code>POST {k.url} → rejected</code>
      </div>
      <div className="mix" aria-hidden="true">
        {groups.map(g => <i key={g.key} style={{ width: `${(g.count / total) * 100}%`, background: g.color }} />)}
      </div>
      <ul className="chips">
        {groups.map(g => (
          <li key={g.key}><i style={{ background: g.color }} />{g.label} <b className="num">{g.count}</b></li>
        ))}
      </ul>
      {groups.map(g => (
        <div className="cat" key={g.key}>
          <h3><i style={{ background: g.color }} />{g.label} <small>{g.count}행</small></h3>
          <table className="reasons">
            <tbody>
              {g.reasons.map(r => (
                <tr key={r.reason}>
                  <td>{r.reason}</td>
                  <td className="ex">
                    {r.rows.slice(0, 3).map(x => (
                      <span key={x.row}>{x.row}행{x.value !== null && <> <code>{x.value === '' ? '(빈 값)' : x.value.trim() === '' ? '(공백)' : x.value}</code></>}</span>
                    ))}
                    {r.rows.length > 3 && <span>외 {r.rows.length - 3}행</span>}
                  </td>
                  <td className="n num">
                    {r.rows.length}행
                    <span className="rbar"><i style={{ width: `${(r.rows.length / max) * 100}%` }} /></span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}
    </div>
  );
}

/* ---------------- 화면 ---------------- */
export default function App() {
  const [months, setMonths] = useState([]);
  const [month, setMonth] = useState('');
  const [shops, setShops] = useState([]);   // 드롭다운 항목 (서버에서 받은 목록)
  const [sales, setSales] = useState([]);
  const [shop, setShop] = useState('');     // 지금 선택된 사업장
  const [stage, setStage] = useState(3);
  const [view, setView] = useState('accepted');
  const [kind, setKind] = useState('settle');
  const [files, setFiles] = useState({});
  const [results, setResults] = useState({});   // 업로드 결과 (파일 종류별)
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [reload, setReload] = useState(0);       // 업로드 성공할 때마다 +1 → 조회 다시 실행

  useEffect(() => {
    fetchMonths()                    // /api/months → [{ value: '2026-11' }, ...]
      .then(list => {
        setMonths(list);
        setMonth(prev => (list.some(x => x.value === prev) ? prev : list[0]?.value || ''));   // 보던 달 유지
      })
      .catch(e => { setMonths([]); setError(e.message); });
  }, [reload]);

  useEffect(() => {
    if (!month) return;
    fetchShops(month)                // /api/shop?month=YYYY-MM → ["SHOP-0001", ...]
      .then(list => {
        setShops(list);
        setShop(prev => (list.includes(prev) ? prev : list[0] || ''));
      })
      .catch(e => { setShops([]); setError(e.message); });
  }, [month, reload]);

  useEffect(() => {
    if (!month) return;
    fetchSales(month)                // /api/sales?month=YYYY-MM
      .then(setSales)
      .catch(e => { setSales([]); setError(e.message); });
  }, [month, reload]);

  // ④ 화면이 처음 뜰 때 한 번만
  const rows = useMemo(() => sales
    .filter(s => s.shop === shop)
    .map(s => {
      const add = stage <= 1 ? 0 : s.add;
      return { ...s, add, rest: s.amt - s.init - add };
    }), [sales, shop, stage]);
  // 단계 카드에 보여줄 판매 1건: 추가 정산 있는 건 → 최초 정산만 있는 건 → 정산 없는 건 순서로 선택
  const shopSales = sales.filter(s => s.shop === shop);
  const tracked = shopSales.find(s => s.add > 0) || shopSales.find(s => s.init > 0) || shopSales[0] || null;

  const result = results[kind] || null;

  async function upload() {
    if (!files[kind]) {               // 파일 없이 누르면 서버에 보내지 않고 안내만
      setError('파일을 먼저 선택해 주세요.');
      return;
    }
    setUploading(true);
    setError('');
    try {
      const r = await uploadCsv(kind, files[kind]);
      setResults(prev => ({ ...prev, [kind]: r }));
      setReload(n => n + 1);   // 업로드 성공 → 월·사업장·판매 다시 조회
    } catch (e) {
      setError(e.message);
    } finally {
      setUploading(false);
    }
  }

  return (
    <>
      <SummaryHeader month={month} onMonth={setMonth} months={months} sales={sales} />
      <BalanceStepper sale={tracked} shop={shop} onShop={setShop} shops={shops} stage={stage} onStage={setStage} />
      <main className="band">
        <div className="wrap main">
          <div>
            <UploadPanel
              kind={kind}
              onKind={setKind}
              file={files[kind]}
              onFile={f => setFiles(prev => ({ ...prev, [kind]: f }))}
              result={result}
              uploading={uploading}
              onUpload={upload}
              onShowFailures={() => setView('rejected')}
            />
            {error && <p role="alert" style={{ color: 'var(--coral)', fontWeight: 600 }}>{error}</p>}
          </div>

          <section className="panel" aria-labelledby="open-h">
            <div className="tbl-head">
              <div>
                <h2 id="open-h">{view === 'accepted' ? '미정산 목록' : '업로드 실패 사유'}</h2>
                <p className="lede" style={{ margin: 0 }}>
                  {view === 'accepted'
                    ? (shop && month
                        ? `${shop} · ${monthNo(month)}월 · ${stage <= 1 ? '최초 정산 시점' : '추가 정산 반영 후'} 잔액이 남은 거래예요.`
                        : '판매 데이터가 올라오면 월·사업장별로 잔액이 남은 거래를 보여줘요.')
                    : '서버 응답의 rejected 목록을 사유별로 묶었어요. 왼쪽에서 파일 종류를 바꾸면 함께 바뀌어요.'}
                </p>
              </div>
              <div className="views" role="group" aria-label="목록 보기">
                <button type="button" aria-pressed={view === 'accepted'} onClick={() => setView('accepted')}>
                  성공 <small>accepted</small>
                </button>
                <button type="button" className="bad" aria-pressed={view === 'rejected'} onClick={() => setView('rejected')}>
                  요청 실패 <small>rejected</small>
                </button>
              </div>
            </div>
            {view === 'accepted' ? (
              <OpenTable rows={rows} stage={stage} focusId={tracked && tracked.id} />
            ) : result ? (
              <RejectedSummary kind={kind} result={result} />
            ) : (
              <div className="done">{KINDS.find(x => x.key === kind).label} 파일을 올리면 실패한 행이 여기에 사유별로 정리돼요.</div>
            )}
          </section>
        </div>
      </main>
    </>
  );
}
