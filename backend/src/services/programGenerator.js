/**
 * Sinh lịch tập từ template + tham số người dùng (hàm thuần, không đụng database).
 *
 * Quy trình cho mỗi buổi:
 * 1. Lấy danh sách slot của kiểu buổi (khởi động, phần chính, giãn cơ).
 * 2. Lấp mỗi slot bằng bài tập phù hợp: đúng slot, trình độ <= trình độ người dùng,
 *    dụng cụ người dùng có, ưu tiên nhóm cơ người dùng muốn tập trung, không trùng trong buổi.
 * 3. Điều chỉnh số hiệp / số bài để vừa thời gian mỗi buổi.
 * 4. Áp hệ số cường độ (repsMultiplier, restSeconds) do luật điều chỉnh quyết định.
 */
const { DAY_TYPES, WEEK_PLANS, SCHEDULE, GOAL_PARAMS, LEVEL_PARAMS } = require('../data/templates');

const SECONDS_PER_REP = 3;
const SLOT_FALLBACK = { pull: 'core', glutes: 'legs', push: 'core' };

// Bộ sinh số ngẫu nhiên có seed để cùng tham số luôn ra cùng một lịch (dễ kiểm thử, dễ demo).
function seededRandom(seedText) {
  let h = 2166136261;
  for (const ch of String(seedText)) {
    h ^= ch.charCodeAt(0);
    h = Math.imul(h, 16777619);
  }
  return () => {
    h += 0x6d2b79f5;
    let t = h;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

function candidatesFor(slot, exercises, params, usedCodes) {
  const equipment = new Set(['none', ...(params.equipment || [])]);
  return exercises.filter(
    (e) => e.slot === slot && e.level <= params.level && equipment.has(e.equipment) && !usedCodes.has(e.code)
  );
}

function pickExercise(slot, exercises, params, usedCodes, rand) {
  let list = candidatesFor(slot, exercises, params, usedCodes);
  if (!list.length && SLOT_FALLBACK[slot]) list = candidatesFor(SLOT_FALLBACK[slot], exercises, params, usedCodes);
  if (!list.length) return null;

  const focus = new Set(params.focus || []);
  // Trọng số: bài đúng trình độ hiện tại, bài có dụng cụ người dùng chọn và bài thuộc nhóm cơ tập trung được ưu tiên.
  const weighted = list.map((e) => {
    let w = 1;
    if (e.level === params.level) w += 2;
    if (e.equipment !== 'none') w += 1.5;
    if (focus.has(e.muscleGroup)) w += 3;
    return { e, w };
  });
  const total = weighted.reduce((s, x) => s + x.w, 0);
  let r = rand() * total;
  for (const x of weighted) {
    r -= x.w;
    if (r <= 0) return x.e;
  }
  return weighted[weighted.length - 1].e;
}

function baseWork(ex, levelVolume, timeBias) {
  if (ex.mode === 'reps') return { reps: Math.max(4, Math.round(ex.defaultReps * levelVolume)), seconds: null };
  return { reps: null, seconds: Math.max(15, Math.round((ex.defaultSeconds * levelVolume * timeBias) / 5) * 5) };
}

function itemSeconds(item) {
  const work = item.reps ? item.reps * SECONDS_PER_REP : item.seconds;
  return item.sets * (work + item.restSeconds);
}

function dayMinutes(items) {
  return Math.round(items.reduce((s, it) => s + itemSeconds(it), 0) / 60);
}

function buildDay(type, dayOfWeek, exercises, params) {
  const tpl = DAY_TYPES[type];
  const goal = GOAL_PARAMS[params.goal] || GOAL_PARAMS.maintain;
  const level = LEVEL_PARAMS[params.level] || LEVEL_PARAMS[1];
  const rand = seededRandom(`${params.seed || ''}|${type}|${dayOfWeek}|${params.level}|${(params.equipment || []).join(',')}`);
  const used = new Set();
  const rest = goal.restSeconds;

  const make = (slot, phase) => {
    const ex = pickExercise(slot, exercises, params, used, rand);
    if (!ex) return null;
    used.add(ex.code);
    const work = phase === 'main' ? baseWork(ex, level.volume, goal.timeBias) : baseWork(ex, 1, 1);
    return {
      exerciseCode: ex.code,
      phase,
      sets: phase === 'main' ? level.sets : 1,
      reps: work.reps,
      seconds: work.seconds,
      restSeconds: phase === 'main' ? rest : 10,
    };
  };

  const warmup = tpl.warmup.map((s) => make(s, 'warmup')).filter(Boolean);
  const main = tpl.main.map((s) => make(s, 'main')).filter(Boolean);
  const cooldown = tpl.cooldown.map((s) => make(s, 'cooldown')).filter(Boolean);

  // Vừa thời gian: thiếu thì thêm hiệp rồi thêm bài, thừa thì bớt bài rồi bớt hiệp.
  const target = params.minutesPerSession * 60;
  const total = () => [...warmup, ...main, ...cooldown].reduce((s, it) => s + itemSeconds(it), 0);
  let extraIdx = 0;
  // Hết bài phù hợp để thêm thì cho phép tăng số hiệp (tối đa 5).
  let maxSets = level.sets + 1;
  for (let guard = 0; guard < 80 && total() < target * 0.9; guard++) {
    const fewest = main.reduce((a, m) => (!a || m.sets < a.sets ? m : a), null);
    if (fewest && fewest.sets < maxSets && total() + itemSeconds({ ...fewest, sets: 1 }) <= target * 1.1) {
      fewest.sets += 1;
    } else if (extraIdx < tpl.extra.length * 2) {
      const it = make(tpl.extra[extraIdx % tpl.extra.length], 'main');
      extraIdx++;
      if (it) main.push(it);
    } else if (maxSets < 5) {
      maxSets += 1;
    } else break;
  }
  for (let guard = 0; guard < 60 && total() > target * 1.1; guard++) {
    const most = main.reduce((a, m) => (!a || m.sets > a.sets ? m : a), null);
    if (most && most.sets > 1) most.sets -= 1;
    else if (main.length > 3) main.pop();
    else if (warmup.length > 1) warmup.pop();
    else if (cooldown.length > 1) cooldown.pop();
    else break;
  }

  // Áp cường độ do luật điều chỉnh (không ảnh hưởng tới việc chọn bài).
  const mult = params.repsMultiplier || 1;
  const restSeconds = params.restSeconds ?? rest;
  main.forEach((m) => {
    if (m.reps) m.reps = Math.max(4, Math.round(m.reps * mult));
    if (m.seconds) m.seconds = Math.max(15, Math.round((m.seconds * mult) / 5) * 5);
    m.restSeconds = restSeconds;
  });

  const items = [...warmup, ...main, ...cooldown];
  return { dayOfWeek, type, title: tpl.title, estimatedMinutes: dayMinutes(items), items };
}

/**
 * @param {object} params {goal, level, minutesPerSession, daysPerWeek, equipment, focus, repsMultiplier, restSeconds, seed}
 * @param {Array} exercises danh sách bài tập (object thuần)
 */
function generateWeek(params, exercises) {
  const plan = WEEK_PLANS[params.goal] || WEEK_PLANS.maintain;
  const days = SCHEDULE[params.daysPerWeek] || SCHEDULE[3];
  return days.map((dow, i) => buildDay(plan[i], dow, exercises, params));
}

function defaultParams(profile, seed) {
  const goal = GOAL_PARAMS[profile.goal] ? profile.goal : 'maintain';
  return {
    goal,
    level: profile.level || 1,
    minutesPerSession: profile.minutesPerSession || 30,
    daysPerWeek: profile.daysPerWeek || 3,
    equipment: profile.equipment && profile.equipment.length ? profile.equipment : ['none'],
    focus: profile.focus || [],
    repsMultiplier: 1,
    restSeconds: GOAL_PARAMS[goal].restSeconds,
    step: 0,
    badWeeks: 0,
    seed,
  };
}

function programName(params) {
  return `${GOAL_PARAMS[params.goal].name} · ${LEVEL_PARAMS[params.level].name}`;
}

module.exports = { generateWeek, defaultParams, programName, dayMinutes, seededRandom };
