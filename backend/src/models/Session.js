const mongoose = require('mongoose');

const sessionSchema = new mongoose.Schema(
  {
    userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', index: true },
    programId: { type: mongoose.Schema.Types.ObjectId, ref: 'UserProgram' },
    // program: buổi tập theo lịch (tính vào luật điều chỉnh); single: tập lẻ một bài (không tính)
    kind: { type: String, enum: ['program', 'single'], default: 'program' },
    dayOfWeek: Number,
    title: String,
    date: { type: Date, index: true },
    durationSeconds: Number,
    plannedCount: Number,
    completedCount: Number,
    plannedSets: Number,
    completedSets: Number,
    completionRate: Number, // 0..1 = completedSets / plannedSets
    feeling: { type: String, enum: ['easy', 'ok', 'hard'], default: 'ok' },
    calories: Number,
    simulated: { type: Boolean, default: false },
    exercises: [
      {
        _id: false,
        exerciseCode: String,
        completed: Boolean,
        sets: Number,
        setsDone: Number,
        reps: Number,
        seconds: Number,
      },
    ],
  },
  { timestamps: true, versionKey: false }
);

module.exports = mongoose.model('Session', sessionSchema);
