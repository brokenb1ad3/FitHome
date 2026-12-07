/**
 * Nạp dữ liệu mẫu:
 * - 67 bài tập (src/data/exercises.json)
 * - Tài khoản mẫu: bb1ad3@fithome.vn / 123456: 2 tuần lịch sử đầy đủ, tuần này mới tập buổi Thứ 2
 */
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const config = require('./config');
const Exercise = require('./models/Exercise');
const User = require('./models/User');
const UserProgram = require('./models/UserProgram');
const Session = require('./models/Session');
const svc = require('./services/programService');
const { startOfWeek, vnDayOfWeek, DAY_MS } = require('./services/weekService');

async function run() {
  await mongoose.connect(config.mongoUri);
  const exercises = require('./data/exercises.json');
  await Exercise.deleteMany({});
  await Exercise.insertMany(exercises);
  svc.clearExerciseCache();
  console.log(`Đã nạp ${exercises.length} bài tập`);

  const email = 'bb1ad3@fithome.vn';
  // Xóa tài khoản mẫu cũ (kể cả email cũ demo@fithome.vn) để tạo lại từ đầu
  for (const old of await User.find({ email: { $in: [email, 'demo@fithome.vn'] } })) {
    await Session.deleteMany({ userId: old._id });
    await UserProgram.deleteMany({ userId: old._id });
    await old.deleteOne();
  }
  const user = await User.create({
    name: 'bb1ad3',
    email,
    passwordHash: await bcrypt.hash('123456', 10),
    onboarded: true,
    profile: {
      goal: 'build_muscle', level: 1, minutesPerSession: 30, daysPerWeek: 6,
      equipment: ['none', 'dumbbell', 'band'], focus: [], gender: null, age: 22, heightCm: 168, weightKg: 67,
    },
  });

  // Lịch sử theo tuần lịch (Thứ 2 - Chủ nhật):
  // - 2 tuần trước: tập đủ, luật R5 tăng cường độ 2 lần (bậc 2/3).
  // - Tuần này: mới tập buổi Thứ 2, các buổi còn lại chưa tập.
  const now = new Date();
  const thisMonday = startOfWeek(now);
  const week1 = new Date(thisMonday.getTime() - 14 * DAY_MS);
  const week2 = new Date(thisMonday.getTime() - 7 * DAY_MS);
  const program = await svc.createProgram(user, new Date(week1.getTime() + 8 * 3600 * 1000));

  async function train(dayDate, completion, feeling) {
    const dow = vnDayOfWeek(dayDate);
    const day = program.days.find((d) => d.dayOfWeek === dow);
    if (!day) return;
    let at = new Date(dayDate.getTime() + 18 * 3600 * 1000); // 18:00
    if (at > now) at = new Date(now.getTime() - 5 * 60 * 1000);
    const exercises = svc.setsForCompletion(day.items, completion);
    await svc.recordSession(user, program, { dayOfWeek: dow, feeling, exercises, durationSeconds: day.estimatedMinutes * 60 }, at, true);
  }

  for (const [start, completion, feeling] of [[week1, 1, 'easy'], [week2, 0.9, 'ok']]) {
    for (let i = 0; i < 7; i++) await train(new Date(start.getTime() + i * DAY_MS), completion, feeling);
    const adj = await svc.adjustProgram(program, start, new Date(start.getTime() + 7 * DAY_MS));
    console.log(`  Tuần ${start.toLocaleDateString('vi-VN')}: ${adj.ruleId}`);
  }
  await train(thisMonday, 1, 'ok');
  console.log('  Tuần này: đã tập buổi Thứ 2');
  console.log(`Tài khoản: ${email} / 123456`);
  await mongoose.disconnect();
}

run().catch((e) => {
  console.error(e);
  process.exit(1);
});
