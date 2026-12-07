/**
 * Template chương trình tập.
 * - DAY_TYPES: mỗi kiểu buổi tập gồm các "slot". Mỗi slot được lấp bằng một bài tập phù hợp.
 * - WEEK_PLANS: thứ tự kiểu buổi trong tuần theo mục tiêu (lấy N buổi đầu theo số buổi/tuần).
 * - SCHEDULE: số buổi/tuần -> các ngày tập (1 = Thứ 2 ... 7 = Chủ nhật).
 * - GOAL_PARAMS / LEVEL_PARAMS: tham số cơ bản theo mục tiêu và trình độ.
 */

const DAY_TYPES = {
  fullbody: {
    title: 'Toàn thân',
    warmup: ['warmup', 'warmup'],
    main: ['legs', 'push', 'pull', 'core', 'cardio', 'glutes'],
    extra: ['legs', 'push', 'core', 'cardio'],
    cooldown: ['stretch', 'stretch'],
  },
  upper: {
    title: 'Thân trên',
    warmup: ['warmup', 'warmup'],
    main: ['push', 'pull', 'push', 'pull', 'core'],
    extra: ['push', 'pull', 'core'],
    cooldown: ['stretch', 'stretch'],
  },
  lower: {
    title: 'Thân dưới',
    warmup: ['warmup', 'warmup'],
    main: ['legs', 'glutes', 'legs', 'glutes', 'core'],
    extra: ['legs', 'glutes', 'cardio'],
    cooldown: ['stretch', 'stretch'],
  },
  cardio: {
    title: 'Cardio đốt mỡ',
    warmup: ['warmup', 'warmup'],
    main: ['cardio', 'cardio', 'legs', 'cardio', 'core', 'cardio'],
    extra: ['cardio', 'core', 'cardio'],
    cooldown: ['stretch', 'stretch'],
  },
  core: {
    title: 'Bụng và cơ lõi',
    warmup: ['warmup', 'warmup'],
    main: ['core', 'core', 'glutes', 'core', 'cardio'],
    extra: ['core', 'core', 'cardio'],
    cooldown: ['stretch', 'stretch'],
  },
};

const WEEK_PLANS = {
  lose_weight: ['fullbody', 'cardio', 'lower', 'fullbody', 'cardio', 'core'],
  build_muscle: ['upper', 'lower', 'fullbody', 'upper', 'lower', 'core'],
  endurance: ['cardio', 'fullbody', 'cardio', 'lower', 'cardio', 'core'],
  maintain: ['fullbody', 'cardio', 'core', 'fullbody', 'lower', 'upper'],
};

const SCHEDULE = {
  2: [1, 4],
  3: [1, 3, 5],
  4: [1, 3, 5, 7],
  5: [1, 2, 4, 5, 7],
  6: [1, 2, 3, 4, 5, 6],
};

const GOAL_PARAMS = {
  lose_weight: { name: 'Giảm cân', restSeconds: 20, timeBias: 1.0 },
  build_muscle: { name: 'Tăng cơ', restSeconds: 45, timeBias: 0.8 },
  endurance: { name: 'Tăng sức bền', restSeconds: 15, timeBias: 1.2 },
  maintain: { name: 'Duy trì sức khỏe', restSeconds: 30, timeBias: 1.0 },
};

const LEVEL_PARAMS = {
  1: { name: 'Cơ bản', sets: 2, volume: 0.8 },
  2: { name: 'Trung bình', sets: 3, volume: 1.0 },
  3: { name: 'Nâng cao', sets: 3, volume: 1.3 },
};

module.exports = { DAY_TYPES, WEEK_PLANS, SCHEDULE, GOAL_PARAMS, LEVEL_PARAMS };
