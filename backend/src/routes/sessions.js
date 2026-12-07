const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const Session = require('../models/Session');
const svc = require('../services/programService');

// Lưu một buổi tập. Body: {dayOfWeek, durationSeconds, feeling, exercises:[{exerciseCode, completed, sets, reps, seconds}]}
router.post('/', ah(async (req, res) => {
  const program = await svc.getActiveProgram(req.user);
  if (!program) return res.status(400).json({ message: 'Bạn chưa có chương trình tập' });
  const session = await svc.recordSession(req.user, program, req.body || {});
  const adjustment = await svc.maybeAdjust(program);
  res.status(201).json({ session, adjustment });
}));

// Lưu buổi tập lẻ. Body: {exerciseCode, sets, reps?, seconds?, completedSets, durationSeconds, feeling}
// Không gọi luật điều chỉnh.
router.post('/single', ah(async (req, res) => {
  const session = await svc.recordSingleSession(req.user, req.body || {});
  if (!session) return res.status(400).json({ message: 'Không tìm thấy bài tập' });
  res.status(201).json({ session, adjustment: null });
}));

router.get('/', ah(async (req, res) => {
  const limit = Math.min(100, Number(req.query.limit) || 30);
  res.json(await Session.find({ userId: req.user._id }).sort({ date: -1 }).limit(limit).lean());
}));

module.exports = router;
