/**
 * Logic tuần tập (hàm thuần, không đụng database):
 * - Phân loại từng buổi tập theo lịch: đúng ngày / tập trước / tập bù / tập thêm.
 * - Tính các buổi trong lịch đã hoàn thành của một tuần, buổi tiếp theo, buổi bỏ lỡ.
 * - Tính streak qua nhiều chương trình (đổi mục tiêu không làm mất chuỗi).
 *
 * Quy ước:
 * - Tuần bắt đầu Thứ 2. dayOfWeek: 1 = Thứ 2 ... 7 = Chủ nhật.
 * - Buổi tập lẻ (kind = 'single') không đưa vào các hàm này.
 * - "Buổi trong lịch" của một tuần lấy theo chương trình đang dùng ở cuối tuần đó (hoặc hiện tại).
 *   Buổi của chương trình cũ trong cùng tuần được quy về theo thứ thực tế đã tập.
 * - Mỗi buổi trong lịch chỉ được tính 1 lần (lấy lần có % hoàn thành cao nhất), các lần khác là "tập thêm".
 * - Streak chỉ tính buổi tập ĐÚNG NGÀY: nội dung của thứ nào tập đúng thứ đó.
 */

const DAY_MS = 24 * 60 * 60 * 1000;

function vnDayOfWeek(date) {
  const d = new Date(date).getDay();
  return d === 0 ? 7 : d;
}

function startOfDay(date) {
  const d = new Date(date);
  d.setHours(0, 0, 0, 0);
  return d;
}

function startOfWeek(date) {
  const d = startOfDay(date);
  return new Date(d.getTime() - (vnDayOfWeek(d) - 1) * DAY_MS);
}

/** Chương trình đang dùng tại thời điểm `date` (chương trình bắt đầu gần nhất trước đó). */
function programAt(programs, date) {
  const t = new Date(date).getTime();
  let found = null;
  for (const p of programs) {
    if (new Date(p.startedAt).getTime() <= t && (!found || new Date(p.startedAt) > new Date(found.startedAt))) found = p;
  }
  return found;
}

function scheduleOf(program) {
  return new Set((program ? program.days : []).map((d) => d.dayOfWeek));
}

const sameId = (a, b) => a != null && b != null && String(a) === String(b);

/**
 * Phân loại các buổi tập theo lịch.
 * @param sessions buổi tập theo chương trình {_id, programId, dayOfWeek, date, completionRate}
 * @param programs tất cả chương trình của người dùng {_id, startedAt, days}
 * @returns Map<sessionId, {category, planDay, counted, weekStart}>
 *   category: 'on_time' | 'early' | 'makeup' | 'extra'
 */
function classifySessions(sessions, programs, now = new Date()) {
  const result = new Map();
  const byWeek = new Map();
  for (const s of sessions) {
    const wk = startOfWeek(s.date).getTime();
    if (!byWeek.has(wk)) byWeek.set(wk, []);
    byWeek.get(wk).push(s);
  }

  for (const [wk, list] of byWeek) {
    const weekEnd = wk + 7 * DAY_MS - 1;
    const program = programAt(programs, Math.min(weekEnd, new Date(now).getTime()));
    const schedule = scheduleOf(program);
    const groups = new Map();

    for (const s of list) {
      const actual = vnDayOfWeek(s.date);
      // Buổi của chương trình đang dùng: tính theo nội dung buổi. Buổi chương trình cũ: theo thứ đã tập.
      const planDay = program && sameId(s.programId, program._id) ? s.dayOfWeek : actual;
      if (!schedule.has(planDay)) {
        result.set(String(s._id), { category: 'extra', planDay, counted: false, weekStart: new Date(wk) });
        continue;
      }
      if (!groups.has(planDay)) groups.set(planDay, []);
      groups.get(planDay).push(s);
    }

    for (const [planDay, group] of groups) {
      // Lần được tính: % hoàn thành cao nhất, bằng nhau thì lấy lần sớm nhất
      const best = [...group].sort((a, b) => (b.completionRate || 0) - (a.completionRate || 0) || new Date(a.date) - new Date(b.date))[0];
      for (const s of group) {
        if (s !== best) {
          result.set(String(s._id), { category: 'extra', planDay, counted: false, weekStart: new Date(wk) });
          continue;
        }
        const actual = vnDayOfWeek(s.date);
        const category = planDay === actual ? 'on_time' : planDay > actual ? 'early' : 'makeup';
        result.set(String(s._id), { category, planDay, counted: true, weekStart: new Date(wk) });
      }
    }
  }
  return result;
}

/** Tình trạng tuần hiện tại của chương trình đang dùng. */
function weekStatus(sessions, programs, program, now = new Date()) {
  const wk = startOfWeek(now).getTime();
  const thisWeek = sessions.filter((s) => startOfWeek(s.date).getTime() === wk);
  const cls = classifySessions(thisWeek, programs, now);
  const completed = new Set();
  let extra = 0;
  for (const s of thisWeek) {
    const c = cls.get(String(s._id));
    if (c.counted) completed.add(c.planDay);
    else extra++;
  }

  const days = [...scheduleOf(program)].sort((a, b) => a - b);
  const today = vnDayOfWeek(now);
  let next = null;
  if (days.includes(today) && !completed.has(today)) next = { dayOfWeek: today, inDays: 0, isToday: true };
  if (!next) {
    const upcoming = days.find((d) => d > today && !completed.has(d));
    if (upcoming) next = { dayOfWeek: upcoming, inDays: upcoming - today, isToday: false };
  }
  if (!next && days.length) next = { dayOfWeek: days[0], inDays: 7 - today + days[0], isToday: false };

  return {
    completed,
    extra,
    planned: days.length,
    next,
    missed: days.filter((d) => d < today && !completed.has(d)),
    doneToday: completed.has(today),
  };
}

/**
 * Streak: đếm lùi từ hôm nay. Ngày có lịch (theo chương trình đang dùng ngày đó) mà tập đúng ngày thì +1,
 * bỏ (không tập đúng ngày) thì dừng. Ngày nghỉ bỏ qua. Hôm nay chưa tập không làm đứt chuỗi.
 */
function computeStreak(sessions, programs, now = new Date()) {
  if (!programs.length) return 0;
  const onTimeDays = new Set(
    sessions.filter((s) => s.dayOfWeek === vnDayOfWeek(s.date)).map((s) => startOfDay(s.date).getTime())
  );
  const earliest = startOfDay(programs.reduce((m, p) => (new Date(p.startedAt) < m ? new Date(p.startedAt) : m), new Date(now))).getTime();
  const today = startOfDay(now).getTime();
  let streak = 0;
  for (let t = today; t >= earliest; t -= DAY_MS) {
    const program = programAt(programs, t + DAY_MS - 1);
    if (!program) break;
    if (!scheduleOf(program).has(vnDayOfWeek(t))) continue;
    if (onTimeDays.has(t)) streak++;
    else if (t !== today) break;
  }
  return streak;
}

/** Gộp buổi tập để đưa vào luật: mỗi buổi trong lịch của mỗi tuần chỉ giữ lần tốt nhất. */
function dedupeForRules(sessions) {
  const best = new Map();
  for (const s of sessions) {
    const key = `${startOfWeek(s.date).getTime()}-${s.dayOfWeek}`;
    const cur = best.get(key);
    if (!cur || (s.completionRate || 0) > (cur.completionRate || 0)) best.set(key, s);
  }
  return [...best.values()];
}

module.exports = {
  DAY_MS, vnDayOfWeek, startOfDay, startOfWeek, programAt, classifySessions, weekStatus, computeStreak, dedupeForRules,
};
