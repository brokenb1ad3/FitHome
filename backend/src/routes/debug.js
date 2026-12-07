const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const svc = require('../services/programService');

// Mô phỏng 1 tuần tập để demo luật điều chỉnh. Body: {scenario: 'good' | 'ok' | 'hard' | 'skip'}
router.post('/simulate-week', ah(async (req, res) => {
  const program = await svc.getActiveProgram(req.user);
  if (!program) return res.status(400).json({ message: 'Bạn chưa có chương trình tập' });
  const adjustment = await svc.simulateWeek(req.user, program, (req.body || {}).scenario);
  res.json({ adjustment, program: await svc.presentProgram(program) });
}));

module.exports = router;
