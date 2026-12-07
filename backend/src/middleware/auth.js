const jwt = require('jsonwebtoken');
const User = require('../models/User');
const config = require('../config');

function signToken(user) {
  return jwt.sign({ sub: user._id.toString() }, config.jwtSecret, { expiresIn: config.jwtExpiresIn });
}

async function requireAuth(req, res, next) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : null;
  if (!token) return res.status(401).json({ message: 'Bạn cần đăng nhập' });
  try {
    const payload = jwt.verify(token, config.jwtSecret);
    const user = await User.findById(payload.sub);
    if (!user) return res.status(401).json({ message: 'Tài khoản không tồn tại' });
    req.user = user;
    next();
  } catch {
    res.status(401).json({ message: 'Phiên đăng nhập đã hết hạn' });
  }
}

module.exports = { signToken, requireAuth };
