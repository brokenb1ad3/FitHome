const mongoose = require('mongoose');

const itemSchema = new mongoose.Schema(
  {
    exerciseCode: String,
    phase: { type: String, enum: ['warmup', 'main', 'cooldown'] },
    sets: Number,
    reps: { type: Number, default: null },
    seconds: { type: Number, default: null },
    restSeconds: Number,
  },
  { _id: false }
);

const daySchema = new mongoose.Schema(
  {
    dayOfWeek: Number, // 1 = Thứ 2 ... 7 = Chủ nhật
    type: String, // fullbody, upper, lower, cardio, core
    title: String,
    estimatedMinutes: Number,
    items: [itemSchema],
  },
  { _id: false }
);

const adjustmentSchema = new mongoose.Schema(
  {
    date: Date,
    ruleId: String,
    title: String,
    message: String,
    metrics: Object,
    changes: Object,
  },
  { _id: false }
);

const userProgramSchema = new mongoose.Schema(
  {
    userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', index: true },
    active: { type: Boolean, default: true },
    name: String,
    totalWeeks: { type: Number, default: 4 },
    startedAt: Date,
    lastAdjustedAt: Date,
    // Tham số hiện tại của chương trình. Luật điều chỉnh thay đổi các giá trị này,
    // sau đó lịch tập được sinh lại từ chúng.
    params: {
      goal: String,
      level: Number,
      minutesPerSession: Number,
      daysPerWeek: Number,
      equipment: [String],
      focus: [String],
      repsMultiplier: { type: Number, default: 1 },
      restSeconds: Number,
      step: { type: Number, default: 0 },
      badWeeks: { type: Number, default: 0 },
    },
    days: [daySchema],
    adjustments: [adjustmentSchema],
  },
  { timestamps: true, versionKey: false }
);

module.exports = mongoose.model('UserProgram', userProgramSchema);
