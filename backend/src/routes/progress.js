const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const { getActiveProgram } = require('../services/programService');
const { summary } = require('../services/progressService');

router.get('/summary', ah(async (req, res) => {
  const program = await getActiveProgram(req.user);
  res.json(await summary(req.user, program));
}));

module.exports = router;
