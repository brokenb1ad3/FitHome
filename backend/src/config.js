require('dotenv').config();
const dns = require('dns');

const mongoUri = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/fithome';

// Chuỗi mongodb+srv:// (Atlas) cần truy vấn DNS loại SRV. DNS của nhiều nhà mạng/router
// không trả lời được loại này (lỗi querySrv ECONNREFUSED), nên dùng DNS công cộng.
if (mongoUri.startsWith('mongodb+srv://')) {
  dns.setServers(['8.8.8.8', '1.1.1.1', '8.8.4.4']);
}

module.exports = {
  port: Number(process.env.PORT) || 3000,
  mongoUri,
  jwtSecret: process.env.JWT_SECRET || 'fithome-dev-secret',
  jwtExpiresIn: '30d',
};
