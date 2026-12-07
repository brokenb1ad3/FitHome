const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const svc = require('../services/programService');

router.get('/current', ah(async (req, res) => {
  const program = await svc.getActiveProgram(req.user);
  if (!program) return res.status(404).json({ message: 'Bạn chưa thiết lập mục tiêu tập luyện' });
  await svc.maybeAdjust(program);
  res.json(await svc.presentProgram(program));
}));

router.get('/adjustments', ah(async (req, res) => {
  const program = await svc.getActiveProgram(req.user);
  res.json(program ? [...program.adjustments].reverse() : []);
}));

router.post('/regenerate', ah(async (req, res) => {
  const program = await svc.createProgram(req.user);
  res.json(await svc.presentProgram(program));
}));

module.exports = router;
