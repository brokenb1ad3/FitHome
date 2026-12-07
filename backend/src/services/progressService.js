const Session = require('../models/Session');
const UserProgram = require('../models/UserProgram');
const week = require('./weekService');

const { DAY_MS, startOfWeek } = week;

/**
 * Thống kê tiến độ.
 * - Số buổi (tuần, tháng, tổng, biểu đồ 4 tuần): chỉ đếm buổi trong lịch đã hoàn thành,
 *   mỗi buổi 1 lần (gồm đúng ngày, tập trước, tập bù). Tập thêm và tập lẻ không tính.
 * - Phút và calo: tính tất cả, kể cả tập thêm và tập lẻ.
 * - Streak: chỉ buổi tập đúng ngày, xuyên suốt các chương trình.
 */
async function summary(user, program, now = new Date()) {
  const all = await Session.find({ userId: user._id }).sort({ date: 1 }).lean();
  const programs = await UserProgram.find({ userId: user._id }).select('_id startedAt days.dayOfWeek').lean();
  const programSessions = all.filter((s) => s.kind !== 'single');
  const cls = week.classifySessions(programSessions, programs, now);
  const counted = programSessions.filter((s) => cls.get(String(s._id)).counted);

  const weekStart = startOfWeek(now);
  const monthStart = new Date(now.getFullYear(), now.getMonth(), 1);
  const minutes = (list) => Math.round(list.reduce((s, x) => s + x.durationSeconds, 0) / 60);
  const calories = (list) => list.reduce((s, x) => s + (x.calories || 0), 0);
  const inRange = (list, from, to) => list.filter((s) => s.date >= from && (!to || s.date < to));

  const status = program ? week.weekStatus(programSessions, programs, program, now) : null;
  const thisWeekAll = inRange(all, weekStart);
  const thisMonthAll = inRange(all, monthStart);

  // 7 ngày của tuần hiện tại: done = buổi trong lịch của thứ đó đã hoàn thành (kể cả tập trước/tập bù)
  const daily = [];
  for (let i = 0; i < 7; i++) {
    const from = new Date(weekStart.getTime() + i * DAY_MS);
    const list = inRange(all, from, new Date(from.getTime() + DAY_MS));
    daily.push({
      dayOfWeek: i + 1,
      date: from,
      minutes: minutes(list),
      sessions: list.filter((s) => s.kind !== 'single').length,
      done: status ? status.completed.has(i + 1) : false,
    });
  }

  // 4 tuần gần nhất
  const weekly = [];
  for (let i = 3; i >= 0; i--) {
    const from = new Date(weekStart.getTime() - i * 7 * DAY_MS);
    const to = new Date(from.getTime() + 7 * DAY_MS);
    weekly.push({ weekStart: from, sessions: inRange(counted, from, to).length, minutes: minutes(inRange(all, from, to)) });
  }

  return {
    week: {
      sessions: status ? status.completed.size : 0,
      planned: status ? status.planned : 0,
      extra: status ? status.extra : 0,
      minutes: minutes(thisWeekAll),
      calories: calories(thisWeekAll),
    },
    month: { sessions: inRange(counted, monthStart).length, minutes: minutes(thisMonthAll), calories: calories(thisMonthAll) },
    total: { sessions: counted.length, minutes: minutes(all), calories: calories(all) },
    streak: week.computeStreak(programSessions, programs, now),
    avgCompletion: counted.length
      ? Math.round((counted.reduce((s, x) => s + (x.completionRate || 0), 0) / counted.length) * 100)
      : 0,
    daily,
    weekly,
  };
}

module.exports = { summary, startOfWeek };
