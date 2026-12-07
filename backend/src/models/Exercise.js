const mongoose = require('mongoose');

const exerciseSchema = new mongoose.Schema(
  {
    code: { type: String, required: true, unique: true },
    name: { type: String, required: true },
    nameVi: { type: String, default: null },
    muscleGroup: { type: String, required: true }, // abs, chest, legs, glutes, shoulders, back, arms, fullbody
    slot: { type: String, required: true }, // warmup, legs, glutes, push, pull, core, cardio, stretch
    level: { type: Number, min: 1, max: 3, required: true },
    equipment: { type: String, enum: ['none', 'dumbbell', 'band'], default: 'none' },
    mode: { type: String, enum: ['reps', 'time'], required: true },
    defaultReps: { type: Number, default: null },
    defaultSeconds: { type: Number, default: null },
    met: { type: Number, default: 4 },
    images: [String],
    instructionsVi: [String],
    instructionsEn: [String],
    youtubeId: { type: String, default: null },
  },
  { versionKey: false }
);

exerciseSchema.index({ name: 'text', nameVi: 'text' });

module.exports = mongoose.model('Exercise', exerciseSchema);
