/**
 * Cập nhật youtubeId (và các thông tin bài tập khác) từ src/data/exercises.json vào database
 * mà KHÔNG xóa tài khoản hay lịch sử tập. Chạy: npm run update-videos
 */
const mongoose = require('mongoose');
const config = require('./config');
const Exercise = require('./models/Exercise');

async function run() {
  await mongoose.connect(config.mongoUri);
  const exercises = require('./data/exercises.json');
  const res = await Exercise.bulkWrite(
    exercises.map((e) => ({ updateOne: { filter: { code: e.code }, update: { $set: e }, upsert: true } }))
  );
  const withVideo = exercises.filter((e) => e.youtubeId).length;
  console.log(`Đã cập nhật ${res.modifiedCount + res.upsertedCount} bài tập (${withVideo}/${exercises.length} bài có video).`);
  console.log('Khởi động lại backend để app thấy dữ liệu mới.');
  await mongoose.disconnect();
}

run().catch((e) => {
  console.error(e);
  process.exit(1);
});
