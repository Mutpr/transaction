import { useEffect, useMemo, useRef, useState } from 'react';
import './App.css';
import { MONTHS, SHOPS, SALES } from './sampleData.js';
import { KINDS, uploadCsv, mockResult, fetchShops, fetchMonths } from './api.js';

const won = n => n.toLocaleString('ko-KR') + '원';
const pct = (a, b) => (b ? Math.round((a / b) * 100) : 0);
const monthNo = v => Number(v.slice(5));


// 거부 사유를 한눈에 보이도록 묶는 분류 (사유 문구로 판단)
const CATS = [
  { key: 'missing', label: '필수 값 누락', color: '#d08a2e', test: r => r.includes('누락') },
  { key: 'format', label: '형식 오류', color: '#891717', test: r => /형식|유효하지|데이터 오류/.test(r) },
  { key: 'ref', label: '없는 데이터 참조', color: '#556eb1', test: r => r.startsWith('없는') },
  { key: 'dup', label: '중복', color: '#7a5aa8', test: r => r.includes('중복') },
  { key: 'rule', label: '금액 규칙 위반', color: '#2f7d7a', test: () => true },
];
const catOf = reason => CATS.find(c => c.test(reason)).key;

/* ---------------- 상단: 조회 월 전체 요약 ---------------- */
function SummaryHeader({ month, onMonth }) {
  const sales = SALES[month] || [];
  const amt = sales.reduce((a, s) => a + s.amt, 0);
  const init = sales.reduce((a, s) => a + s.init, 0);
  const add = sales.reduce((a, s) => a + s.add, 0);
  const open = sales.filter(s => s.amt - s.init - s.add > 0);
  const rest = amt - init - add;
  const settleCount = sales.filter(s => s.init > 0).length + sales.filter(s => s.add > 0).length;
  const m = monthNo(month);
  return (
    <header className="top band">
      <div className="wrap">
        <div className="head">
          <div>
            <h1>{open.length ? `${m}월 미정산 ${open.length}건, 잔액 ${won(rest)}` : `${m}월 미정산 0건, 모두 정산됐어요`}</h1>
            <p>
              {open.length
                ? `전체 사업장 판매 ${sales.length}건 중 ${open.map(s => s.id).join(', ')}이 아직 다 정산되지 않았어요.`
                : `판매 ${won(amt)}과 정산 ${won(init + add)}이 같아요.`}
            </p>
          </div>
          <label className="pick">
            조회 월
            <select value={month} onChange={e => onMonth(e.target.value)}>
              {MONTHS.map(x => <option key={x.value} value={x.value}>{x.label}</option>)}
            </select>
          </label>
        </div>
        <div className="kpis">
          <div className="kpi"><span>판매 합계</span><b className="num">{won(amt)}</b><small>{sales.length}건</small></div>
          <div className="kpi"><span>정산 합계</span><b className="num">{won(init + add)}</b><small>최초 {won(init)} · 추가 {won(add)} · {settleCount}건</small></div>
          <div className={'kpi' + (rest ? ' alert' : '')}><span>미정산 잔액</span><b className="num">{won(rest)}</b><small>{open.length}건</small></div>
        </div>
        <p className="sample">화면의 판매·정산 수치는 시안용 샘플이에요.</p>
      </div>
    </header>
  );
}

/* ---------------- 거래 하나의 잔액 단계 ---------------- */
function Meter({ amt, init, add }) {
  return (
    <span className="meter" aria-hidden="true">
      <i className="init" style={{ width: `${pct(init, amt)}%` }} />
      <i className="add" style={{ width: `${pct(add, amt)}%` }} />
    </span>
  );
}

function BalanceStepper({ sale, shop, onShop, shops, stage, onStage }) {
  const cards = sale && [
    {
      name: '최초 정산',
      value: won(sale.init),
      cls: '',
      meter: <Meter amt={sale.amt} init={sale.init} add={0} />,
      desc: `거래대금 ${won(sale.amt)} 중 ${pct(sale.init, sale.amt)}% 정산`,
    },
    {
      name: '추가 정산',
      value: `+${won(sale.add)}`,
      cls: '',
      meter: <Meter amt={sale.amt} init={sale.init} add={sale.add} />,
      desc: `추가 정산 후 잔액 ${won(sale.amt - sale.init - sale.add)}`,
    },
    {
      name: '남은 거래대금',
      value: won(sale.amt - sale.init - sale.add),
      cls: sale.amt - sale.init - sale.add ? 'rest' : 'zero',
      meter: <Meter amt={sale.amt} init={sale.init} add={sale.add} />,
      desc: `${won(sale.amt)} − 최초 ${won(sale.init)} − 추가 ${won(sale.add)}`,
    },
  ];

  return (
    <section className="steps band" aria-labelledby="steps-h">
      <div className="wrap">
        <div className="steps-head">
          <div>
            <h2 id="steps-h">{sale ? `${sale.id} 잔액이 바뀌는 순서` : '잔액이 바뀌는 순서'}</h2>
            <p className="lede">최초 정산과 추가 정산을 거쳐 거래대금이 얼마 남았는지 보여줘요. 단계를 누르면 아래 미정산 목록이 그 시점 기준으로 바뀌어요.</p>
          </div>
          <label className="pick">
            사업장
            <select value={shop} onChange={e => onShop(e.target.value)}>
              {shops.map(s => <option key={s}>{s}</option>)}
            </select>
          </label>
        </div>
        {sale ? (
          <div className="track">
            {cards.map((c, i) => (
              <button key={c.name} type="button" className="stage" aria-pressed={i === stage} onClick={() => onStage(i)}>
                <span className="t">{i + 1}단계 · <b>{c.name}</b></span>
                {c.meter}
                <span className={`v num ${c.cls}`}>{c.value}</span>
                <span className="d">{c.desc}</span>
              </button>
            ))}
          </div>
        ) : (
          <p className="none">이 달에는 {shop}의 추가 정산된 거래가 없어요.</p>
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
            <div className="msg">
              <span>{fail ? `${k.label} 실패 ${fail}행은 고쳐서 다시 올려 주세요.` : `${k.label} ${result.accepted}행을 모두 적재했어요.`}</span>
              {fail > 0 && <button type="button" className="link" onClick={onShowFailures}>실패 사유 보기</button>}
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
              <td className={'num' + (stage === 0 ? ' dim' : '')}>{stage === 0 ? '—' : won(r.add)}</td>
              <td className="num rest">{won(r.rest)}</td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <td colSpan="2">합계 {open.length}건</td>
            <td className="num">{won(sum('amt'))}</td>
            <td className="num">{won(sum('init'))}</td>
            <td className="num">{stage === 0 ? '—' : won(sum('add'))}</td>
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
  const [month, setMonth] = useState(MONTHS[0].value);
  const [shops, setShops] = useState([]);   // 드롭다운 항목 (서버에서 받은 목록)
  const [shop, setShop] = useState('');     // 지금 선택된 사업장
  const [stage, setStage] = useState(2);
  const [view, setView] = useState('accepted');
  const [kind, setKind] = useState('settle');
  const [files, setFiles] = useState({});
  // 처음에는 검증용 파일의 마지막 업로드 결과를 보여줍니다. 실제 연동 시 빈 객체 {}로 시작하면 됩니다.
  const [results, setResults] = useState(() => Object.fromEntries(KINDS.map(k => [k.key, mockResult(k.key)])));
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchShops().then(list => {      // ① /api/shops 호출 → ["SHOP-0001", ...]
      setShops(list);                // ② 드롭다운 항목 저장
      if (list.length) setShop(list[0]);  // ③ 첫 번째를 기본 선택값으로
    });
  }, []);

  const rows = useMemo(() => (SALES[month] || [])
    .filter(s => s.shop === shop)
    .map(s => {
      const add = stage === 0 ? 0 : s.add;
      return { ...s, add, rest: s.amt - s.init - add };
    }), [month, shop, stage]);
  const tracked = (SALES[month] || []).filter(s => s.shop === shop).find(s => s.add > 0) || null;

  const result = results[kind] || null;

  async function upload() {
    setUploading(true);
    setError('');
    try {
      const r = await uploadCsv(kind, files[kind]);
      setResults(prev => ({ ...prev, [kind]: r }));
    } catch (e) {
      setError(e.message);
    } finally {
      setUploading(false);
    }
  }

  return (
    <>
      <SummaryHeader month={month} onMonth={setMonth} />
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
                    ? `${shop} · ${monthNo(month)}월 · ${stage === 0 ? '최초 정산 시점' : '추가 정산 반영 후'} 잔액이 남은 거래예요.`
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
