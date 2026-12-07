const mongoose = require('mongoose');

const profileSchema = new mongoose.Schema(
  {
    goal: { type: String, enum: ['lose_weight', 'build_muscle', 'endurance', 'maintain'], default: 'lose_weight' },
    level: { type: Number, min: 1, max: 3, default: 1 },
    minutesPerSession: { type: Number, min: 10, max: 60, default: 30 },
    daysPerWeek: { type: Number, min: 2, max: 6, default: 3 },
    equipment: { type: [String], default: ['none'] },
    focus: { type: [String], default: [] },
    gender: { type: String, enum: ['male', 'female', 'other', null], default: null },
    age: { type: Number, default: null },
    heightCm: { type: Number, default: null },
    weightKg: { type: Number, default: null },
  },
  { _id: false }
);

const userSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, trim: true },
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    passwordHash: { type: String, required: true },
    onboarded: { type: Boolean, default: false },
    profile: { type: profileSchema, default: () => ({}) },
  },
  { timestamps: true, versionKey: false }
);

userSchema.methods.toPublic = function toPublic() {
  return {
    id: this._id.toString(),
    name: this.name,
    email: this.email,
    onboarded: this.onboarded,
    profile: this.profile,
  };
};

module.exports = mongoose.model('User', userSchema);
