const Session = require('./models/Session');

/**
 * Chuyển các buổi tập lưu trước khi tính hoàn thành theo hiệp sang cách tính mới.
 * Buổi cũ chỉ biết bài nào "xong": bài xong = làm đủ hiệp, bài chưa xong = 0 hiệp.
 * Chạy mỗi lần khởi động backend, chỉ đụng tới buổi chưa có plannedSets nên chạy lại không sao.
 */
function convert(s) {
  if (s.kind === 'single') {
    const planned = s.plannedCount || (s.exercises[0] && s.exercises[0].sets) || 1;
    const done = Math.min(planned, s.completedCount || 0);
    return { plannedSets: planned, completedSets: done, completionRate: done / planned, exercises: s.exercises.map((e) => ({ ...e, setsDone: done })) };
  }
  const exercises = (s.exercises || []).map((e) => {
    const sets = e.sets || 1;
    const setsDone = Math.min(sets, Math.max(0, e.setsDone != null ? e.setsDone : e.completed ? sets : 0));
    return { ...e, sets, setsDone };
  });
  const plannedSets = exercises.reduce((n, e) => n + e.sets, 0);
  if (!plannedSets) return null;
  const completedSets = exercises.reduce((n, e) => n + e.setsDone, 0);
  return { plannedSets, completedSets, completionRate: completedSets / plannedSets, exercises };
}

async function migrateSessionSets() {
  const old = await Session.find({ plannedSets: { $exists: false } }).lean();
  const ops = old
    .map((s) => ({ s, set: convert(s) }))
    .filter((x) => x.set)
    .map(({ s, set }) => ({ updateOne: { filter: { _id: s._id }, update: { $set: set } } }));
  if (ops.length) await Session.bulkWrite(ops);
  return ops.length;
}

module.exports = { migrateSessionSets, convert };
