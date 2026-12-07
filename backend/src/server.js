const mongoose = require('mongoose');
const app = require('./app');
const config = require('./config');
const { migrateSessionSets } = require('./migrations');

mongoose
  .connect(config.mongoUri)
  .then(async () => {
    const n = await migrateSessionSets();
    if (n) console.log(`Đã chuyển ${n} buổi tập cũ sang tính hoàn thành theo hiệp`);
    app.listen(config.port, '0.0.0.0', () => {
      console.log(`FitHome API đang chạy tại http://localhost:${config.port}`);
      console.log('Máy ảo Android gọi API qua http://10.0.2.2:' + config.port);
    });
  })
  .catch((err) => {
    console.error('Không kết nối được MongoDB:', err.message);
    console.error('Kiểm tra MongoDB đã chạy chưa và MONGODB_URI trong file .env');
    process.exit(1);
  });
