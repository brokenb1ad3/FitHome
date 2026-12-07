const router = require('express').Router();
const bcrypt = require('bcryptjs');
const User = require('../models/User');
const { signToken } = require('../middleware/auth');
const ah = require('../middleware/asyncHandler');

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

router.post('/register', ah(async (req, res) => {
  const { name, email, password } = req.body || {};
  if (!name || !name.trim()) return res.status(400).json({ message: 'Nhập họ tên' });
  if (!email || !EMAIL_RE.test(email)) return res.status(400).json({ message: 'Email không hợp lệ' });
  if (!password || password.length < 6) return res.status(400).json({ message: 'Mật khẩu cần ít nhất 6 ký tự' });
  if (await User.exists({ email: email.toLowerCase() })) return res.status(409).json({ message: 'Email này đã được đăng ký' });

  const user = await User.create({ name: name.trim(), email, passwordHash: await bcrypt.hash(password, 10) });
  res.status(201).json({ token: signToken(user), user: user.toPublic() });
}));

router.post('/login', ah(async (req, res) => {
  const { email, password } = req.body || {};
  const user = email ? await User.findOne({ email: String(email).toLowerCase() }) : null;
  if (!user || !(await bcrypt.compare(password || '', user.passwordHash))) {
    return res.status(401).json({ message: 'Email hoặc mật khẩu không đúng' });
  }
  res.json({ token: signToken(user), user: user.toPublic() });
}));

module.exports = router;
