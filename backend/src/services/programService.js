const Exercise = require('../models/Exercise');
const UserProgram = require('../models/UserProgram');
const Session = require('../models/Session');
const User = require('../models/User');
const { generateWeek, defaultParams, programName } = require('./programGenerator');
const { evaluate } = require('./rulesEngine');
const { GOAL_PARAMS } = require('../data/templates');
const week = require('./weekService');

const { DAY_MS, vnDayOfWeek, startOfDay } = week;
const ADJUST_EVERY_DAYS = 7;
// Các tham số cường độ được giữ lại khi người dùng chỉ đổi dụng cụ, nhóm cơ, thời gian hoặc số buổi
const CARRY_KEYS = ['repsMultiplier', 'restSeconds', 'step', 'badWeeks'];

let exerciseCache = null;
async function allExercises() {
  if (!exerciseCache) exerciseCache = await Exercise.find().lean();
  return exerciseCache;
}
function clearExerciseCache() {
  exerciseCache = null;
}

/**
 * Tạo chương trình mới. keepIntensity = true thì giữ mức cường độ của chương trình đang dùng
 * (dùng khi chỉ đổi dụng cụ, nhóm cơ, thời gian hoặc số buổi; đổi mục tiêu/trình độ thì đặt lại).
 */
async function createProgram(user, startedAt = new Date(), { keepIntensity = false } = {}) {
  const old = keepIntensity ? await UserProgram.findOne({ userId: user._id, active: true }).lean() : null;
  await UserProgram.updateMany({ userId: user._id, active: true }, { active: false });
  const params = defaultParams(user.profile, user._id.toString());
  if (old && old.params) for (const k of CARRY_KEYS) if (old.params[k] !== undefined) params[k] = old.params[k];
  const days = generateWeek(params, await allExercises());
  return UserProgram.create({
    userId: user._id,
    name: programName(params),
    startedAt,
    lastAdjustedAt: startedAt,
    params,
    days,
    adjustments: [],
  });
}

async function getActiveProgram(user) {
  let program = await UserProgram.findOne({ userId: user._id, active: true });
  if (!program && user.onboarded) program = await createProgram(user);
  return program;
}

async function regenerate(program) {
  const { params } = program.toObject();
  program.days = generateWeek({ ...params, seed: program.userId.toString() }, await allExercises());
  program.name = programName(params);
}

/** Áp luật cho các buổi tập trong khoảng [from, to) và lưu kết quả vào chương trình. */
async function adjustProgram(program, from, to) {
  const raw = await Session.find({ userId: program.userId, programId: program._id, kind: { $ne: 'single' }, date: { $gte: from, $lt: to } }).lean();
  // Mỗi buổi trong lịch chỉ tính 1 lần (lần tốt nhất); tập lặp lại không làm sai số buổi
  const sessions = week.dedupeForRules(raw);
  const weeks = Math.max(1, Math.round((to - from) / (7 * DAY_MS)));
  const current = program.toObject().params;
  const result = evaluate(sessions, { ...current, baseRestSeconds: GOAL_PARAMS[current.goal].restSeconds }, weeks);
  delete result.params.baseRestSeconds;

  program.params = result.params;
  program.lastAdjustedAt = to;
  program.adjustments.push({
    date: to,
    ruleId: result.ruleId,
    title: result.title,
    message: result.message,
    metrics: result.metrics,
    changes: result.changes,
  });
  await regenerate(program);
  await program.save();

  // Đồng bộ trình độ và thời lượng mới vào hồ sơ người dùng
  if (result.changes.level || result.changes.minutesPerSession) {
    const set = {};
    if (result.changes.level) set['profile.level'] = result.params.level;
    if (result.changes.minutesPerSession) set['profile.minutesPerSession'] = result.params.minutesPerSession;
    await User.updateOne({ _id: program.userId }, { $set: set });
  }
  return program.adjustments[program.adjustments.length - 1];
}

/** Nếu đã đủ 7 ngày kể từ lần điều chỉnh trước thì chạy luật. */
async function maybeAdjust(program, now = new Date()) {
  if (now - program.lastAdjustedAt < ADJUST_EVERY_DAYS * DAY_MS) return null;
  return adjustProgram(program, program.lastAdjustedAt, now);
}

function estimateCalories(items, exercises, weightKg, durationSeconds) {
  const map = new Map(exercises.map((e) => [e.code, e]));
  const mets = items.map((it) => (map.get(it.exerciseCode) || {}).met || 4);
  const avgMet = mets.length ? mets.reduce((a, b) => a + b, 0) / mets.length : 4;
  return Math.round(avgMet * (weightKg || 60) * (durationSeconds / 3600));
}

/** Dữ liệu giả: chia số hiệp đã làm theo tỉ lệ hoàn thành (làm lần lượt từ bài đầu). */
function setsForCompletion(items, completion) {
  let left = Math.round(items.reduce((n, it) => n + it.sets, 0) * completion);
  return items.map((it) => {
    const setsDone = Math.min(it.sets, left);
    left -= setsDone;
    return { exerciseCode: it.exerciseCode, setsDone, sets: it.sets, reps: it.reps, seconds: it.seconds };
  });
}

async function recordSession(user, program, body, date = new Date(), simulated = false) {
  const day = program.days.find((d) => d.dayOfWeek === body.dayOfWeek) || program.days[0];
  const sent = Array.isArray(body.exercises) ? body.exercises : [];
  // Hoàn thành tính theo số hiệp: số hiệp đã làm / tổng số hiệp của buổi.
  // Một bài chỉ tính là "xong" khi làm đủ tất cả các hiệp.
  const exercises = day.items.map((it, i) => {
    const e = (sent[i] && sent[i].exerciseCode === it.exerciseCode ? sent[i] : sent.find((x) => x.exerciseCode === it.exerciseCode)) || {};
    const raw = e.setsDone != null ? Number(e.setsDone) : e.completed ? it.sets : 0;
    const setsDone = Math.min(it.sets, Math.max(0, Math.round(raw) || 0));
    return { exerciseCode: it.exerciseCode, completed: setsDone >= it.sets, sets: it.sets, setsDone, reps: e.reps ?? it.reps, seconds: e.seconds ?? it.seconds };
  });
  const planned = exercises.length;
  const completed = exercises.filter((e) => e.completed).length;
  const plannedSets = exercises.reduce((n, e) => n + e.sets, 0);
  const completedSets = exercises.reduce((n, e) => n + e.setsDone, 0);
  const duration = Math.max(60, Number(body.durationSeconds) || day.estimatedMinutes * 60);
  return Session.create({
    userId: user._id,
    programId: program._id,
    dayOfWeek: day.dayOfWeek,
    title: day.title,
    date,
    durationSeconds: duration,
    plannedCount: planned,
    completedCount: completed,
    plannedSets,
    completedSets,
    completionRate: plannedSets ? Math.min(1, completedSets / plannedSets) : 0,
    feeling: ['easy', 'ok', 'hard'].includes(body.feeling) ? body.feeling : 'ok',
    calories: estimateCalories(day.items, await allExercises(), user.profile.weightKg, duration),
    simulated,
    exercises,
  });
}

/**
 * Lưu buổi tập lẻ (một bài chọn từ thư viện). Ghi vào lịch sử, cộng phút và calo,
 * nhưng KHÔNG tính vào luật điều chỉnh, streak hay số buổi theo kế hoạch.
 */
async function recordSingleSession(user, body, date = new Date()) {
  const ex = (await allExercises()).find((e) => e.code === body.exerciseCode);
  if (!ex) return null;
  const sets = Math.max(1, Number(body.sets) || 1);
  const completedSets = Math.min(sets, Math.max(0, Number(body.completedSets) || 0));
  const duration = Math.max(30, Number(body.durationSeconds) || 60);
  return Session.create({
    userId: user._id,
    kind: 'single',
    title: ex.nameVi ? `${ex.name} (${ex.nameVi})` : ex.name,
    date,
    durationSeconds: duration,
    plannedCount: sets,
    completedCount: completedSets,
    plannedSets: sets,
    completedSets,
    completionRate: completedSets / sets,
    feeling: ['easy', 'ok', 'hard'].includes(body.feeling) ? body.feeling : 'ok',
    calories: Math.round((ex.met || 4) * (user.profile.weightKg || 60) * (duration / 3600)),
    exercises: [{
      exerciseCode: ex.code, completed: completedSets >= sets, sets, setsDone: completedSets,
      reps: body.reps ?? null, seconds: body.seconds ?? null,
    }],
  });
}

const SCENARIOS = {
  good: { completion: 1, feeling: 'easy', attend: 1 },
  ok: { completion: 0.9, feeling: 'ok', attend: 1 },
  hard: { completion: 0.85, feeling: 'hard', attend: 1 },
  skip: { completion: 0.7, feeling: 'ok', attend: 0.25 },
};

/**
 * Mô phỏng 1 tuần tập để demo luật điều chỉnh:
 * 1. Lùi toàn bộ lịch sử (buổi tập, ngày bắt đầu, các lần điều chỉnh) về quá khứ 7 ngày.
 * 2. Tạo các buổi tập giả trong 7 ngày vừa trống theo kịch bản.
 * 3. Chạy luật trên 7 ngày đó.
 */
async function simulateWeek(user, program, scenarioName = 'good', now = new Date()) {
  const sc = SCENARIOS[scenarioName] || SCENARIOS.good;
  const shift = 7 * DAY_MS;

  const old = await Session.find({ userId: user._id }).select('_id date').lean();
  if (old.length) {
    await Session.bulkWrite(old.map((s) => ({ updateOne: { filter: { _id: s._id }, update: { $set: { date: new Date(s.date - shift) } } } })));
  }
  await UserProgram.updateMany({ userId: user._id, active: false }, [{ $set: { startedAt: { $subtract: ['$startedAt', shift] } } }]);
  program.startedAt = new Date(program.startedAt - shift);
  program.adjustments.forEach((a) => { a.date = new Date(a.date - shift); });

  const windowStart = startOfDay(new Date(now - shift));
  const scheduled = [];
  for (let i = 0; i < 7; i++) {
    const d = new Date(windowStart.getTime() + i * DAY_MS);
    if (program.days.some((day) => day.dayOfWeek === vnDayOfWeek(d))) scheduled.push(d);
  }
  const attendCount = Math.max(sc.attend < 1 ? 1 : scheduled.length, Math.round(scheduled.length * sc.attend));
  for (const d of scheduled.slice(0, attendCount)) {
    const day = program.days.find((x) => x.dayOfWeek === vnDayOfWeek(d));
    const exercises = setsForCompletion(day.items, sc.completion);
    const at = new Date(d.getTime() + 18 * 60 * 60 * 1000); // 18:00
    await recordSession(user, program, { dayOfWeek: day.dayOfWeek, feeling: sc.feeling, exercises, durationSeconds: day.estimatedMinutes * 60 }, at, true);
  }

  return adjustProgram(program, windowStart, now);
}

/** Gắn thông tin bài tập vào chương trình và tính buổi tập tiếp theo. */
async function presentProgram(program, now = new Date()) {
  const map = new Map((await allExercises()).map((e) => [e.code, e]));
  const obj = program.toObject();
  const days = obj.days.map((d) => ({
    ...d,
    items: d.items.map((it) => ({ ...it, exercise: publicExercise(map.get(it.exerciseCode)) })),
  }));

  const { sessions, programs } = await loadTraining(program.userId);
  const status = week.weekStatus(sessions, programs, obj, now);
  // % chương trình: số buổi được tính (không phải tập thêm) của chương trình hiện tại
  const cls = week.classifySessions(sessions, programs, now);
  const totalSessions = sessions.filter((x) => String(x.programId) === String(obj._id) && cls.get(String(x._id)).counted).length;

  const plannedTotal = obj.totalWeeks * obj.params.daysPerWeek;
  return {
    id: obj._id.toString(),
    name: obj.name,
    startedAt: obj.startedAt,
    lastAdjustedAt: obj.lastAdjustedAt,
    totalWeeks: obj.totalWeeks,
    weekNumber: Math.min(obj.totalWeeks, Math.floor((now - obj.startedAt) / (7 * DAY_MS)) + 1),
    progressPercent: Math.min(100, Math.round((totalSessions / plannedTotal) * 100)),
    params: obj.params,
    days,
    next: status.next,
    missed: status.missed,
    doneToday: status.doneToday,
    latestAdjustment: obj.adjustments.length ? obj.adjustments[obj.adjustments.length - 1] : null,
  };
}

/** Buổi tập theo chương trình (không gồm tập lẻ) và tất cả chương trình của người dùng. */
async function loadTraining(userId) {
  const [sessions, programs] = await Promise.all([
    Session.find({ userId, kind: { $ne: 'single' } }).sort({ date: 1 }).lean(),
    UserProgram.find({ userId }).select('_id startedAt days.dayOfWeek active').lean(),
  ]);
  return { sessions, programs };
}

function publicExercise(e) {
  if (!e) return null;
  const { _id, ...rest } = e;
  return rest;
}

module.exports = {
  setsForCompletion, createProgram, getActiveProgram, maybeAdjust, adjustProgram, recordSession, recordSingleSession, simulateWeek,
  presentProgram, publicExercise, allExercises, clearExerciseCache, loadTraining, vnDayOfWeek, startOfDay, DAY_MS,
};
