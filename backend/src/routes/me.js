const router = require('express').Router();
const ah = require('../middleware/asyncHandler');
const { createProgram } = require('../services/programService');

const PROGRAM_KEYS = ['goal', 'level', 'minutesPerSession', 'daysPerWeek', 'equipment', 'focus'];

router.get('/', (req, res) => res.json(req.user.toPublic()));

// Dùng cho cả onboarding lần đầu và sửa hồ sơ. Đổi thông số tập luyện thì tạo chương trình mới.
router.put('/profile', ah(async (req, res) => {
  const user = req.user;
  const body = req.body || {};
  if (body.name && String(body.name).trim()) user.name = String(body.name).trim();

  const before = JSON.stringify(PROGRAM_KEYS.map((k) => user.profile[k]));
  const beforeGoal = user.profile.goal;
  const beforeLevel = user.profile.level;
  const allowed = [...PROGRAM_KEYS, 'gender', 'age', 'heightCm', 'weightKg'];
  for (const k of allowed) if (body[k] !== undefined) user.profile[k] = body[k];
  if (!user.profile.equipment || !user.profile.equipment.length) user.profile.equipment = ['none'];

  const changed = before !== JSON.stringify(PROGRAM_KEYS.map((k) => user.profile[k]));
  const firstTime = !user.onboarded;
  user.onboarded = true;
  try {
    await user.save();
  } catch (e) {
    if (e.name === 'ValidationError') return res.status(400).json({ message: 'Thông tin không hợp lệ' });
    throw e;
  }
  // Đổi mục tiêu hoặc trình độ: chương trình mới với cường độ mặc định.
  // Chỉ đổi dụng cụ, nhóm cơ, thời gian, số buổi: giữ mức cường độ đang có.
  const keepIntensity = !firstTime && beforeGoal === user.profile.goal && beforeLevel === user.profile.level;
  if (firstTime || changed) await createProgram(user, new Date(), { keepIntensity });
  res.json({ user: user.toPublic(), programChanged: firstTime || changed });
}));

module.exports = router;
