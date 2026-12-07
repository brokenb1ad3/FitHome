const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const { allExercises, publicExercise } = require('../services/programService');

const norm = (s) => String(s || '').normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/đ/gi, 'd').toLowerCase();

// GET /api/exercises?q=squat&muscle=legs&level=1&equipment=none&slot=core
router.get('/', ah(async (req, res) => {
  const { q, muscle, level, equipment, slot } = req.query;
  let list = await allExercises();
  if (q) {
    const nq = norm(q);
    list = list.filter((e) => norm(e.name).includes(nq) || norm(e.nameVi).includes(nq));
  }
  if (muscle) list = list.filter((e) => e.muscleGroup === muscle);
  if (level) list = list.filter((e) => e.level === Number(level));
  if (equipment) list = list.filter((e) => e.equipment === equipment);
  if (slot) list = list.filter((e) => e.slot === slot);
  list = [...list].sort((a, b) => a.level - b.level || a.name.localeCompare(b.name));
  res.json(list.map(publicExercise));
}));

router.get('/:code', ah(async (req, res) => {
  const e = (await allExercises()).find((x) => x.code === req.params.code);
  if (!e) return res.status(404).json({ message: 'Không tìm thấy bài tập' });
  res.json(publicExercise(e));
}));

module.exports = router;
