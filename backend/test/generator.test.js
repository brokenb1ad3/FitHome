const exercises = require('../src/data/exercises.json');
const { generateWeek, defaultParams } = require('../src/services/programGenerator');
const { evaluate } = require('../src/services/rulesEngine');

const byCode = new Map(exercises.map((e) => [e.code, e]));
const profile = { goal: 'lose_weight', level: 1, minutesPerSession: 30, daysPerWeek: 4, equipment: ['none'], focus: [] };

describe('programGenerator', () => {
  test('sinh đúng số buổi và đúng ngày theo số buổi/tuần', () => {
    const days = generateWeek(defaultParams(profile, 'u1'), exercises);
    expect(days.map((d) => d.dayOfWeek)).toEqual([1, 3, 5, 7]);
    expect(days.map((d) => d.type)).toEqual(['fullbody', 'cardio', 'lower', 'fullbody']);
  });

  test('chỉ chọn bài phù hợp trình độ và dụng cụ, không trùng bài trong buổi', () => {
    for (const equipment of [['none'], ['dumbbell'], ['band', 'dumbbell']]) {
      for (const level of [1, 2, 3]) {
        const days = generateWeek(defaultParams({ ...profile, level, equipment }, 'u2'), exercises);
        for (const d of days) {
          const codes = d.items.map((i) => i.exerciseCode);
          expect(new Set(codes).size).toBe(codes.length);
          for (const c of codes) {
            const e = byCode.get(c);
            expect(e.level).toBeLessThanOrEqual(level);
            expect(['none', ...equipment]).toContain(e.equipment);
          }
        }
      }
    }
  });

  test('thời lượng ước tính gần với thời gian người dùng chọn', () => {
    for (const goal of ['lose_weight', 'build_muscle', 'endurance', 'maintain']) {
      for (const minutes of [15, 20, 30, 45]) {
        for (const days of [2, 3, 4, 5, 6]) {
          const week = generateWeek(defaultParams({ ...profile, goal, minutesPerSession: minutes, daysPerWeek: days }, 'u3'), exercises);
          expect(week).toHaveLength(days);
          for (const d of week) {
            expect(d.estimatedMinutes).toBeGreaterThanOrEqual(Math.floor(minutes * 0.75));
            expect(d.estimatedMinutes).toBeLessThanOrEqual(Math.ceil(minutes * 1.25));
          }
        }
      }
    }
  });

  test('cùng tham số luôn ra cùng lịch; tăng hệ số thì tăng số lần lặp nhưng giữ nguyên bài', () => {
    const p = defaultParams(profile, 'u4');
    const a = generateWeek(p, exercises);
    const b = generateWeek({ ...p, repsMultiplier: 1.2 }, exercises);
    expect(generateWeek(p, exercises)).toEqual(a);
    expect(b.map((d) => d.items.map((i) => i.exerciseCode))).toEqual(a.map((d) => d.items.map((i) => i.exerciseCode)));
    const repsA = a[0].items.filter((i) => i.phase === 'main' && i.reps).map((i) => i.reps);
    const repsB = b[0].items.filter((i) => i.phase === 'main' && i.reps).map((i) => i.reps);
    repsB.forEach((r, i) => expect(r).toBeGreaterThanOrEqual(repsA[i]));
    expect(repsB.reduce((s, x) => s + x, 0)).toBeGreaterThan(repsA.reduce((s, x) => s + x, 0));
  });

  test('ưu tiên nhóm cơ tập trung', () => {
    const count = (focus) => generateWeek(defaultParams({ ...profile, goal: 'maintain', focus }, 'u5'), exercises)
      .flatMap((d) => d.items).filter((i) => byCode.get(i.exerciseCode).muscleGroup === 'abs').length;
    expect(count(['abs'])).toBeGreaterThanOrEqual(count([]));
  });
});

describe('rulesEngine', () => {
  const base = { ...defaultParams(profile, 'x'), baseRestSeconds: 20 };
  const s = (n, completionRate, feeling) => Array.from({ length: n }, () => ({ completionRate, feeling }));

  test('R5: tập đủ, hoàn thành tốt -> tăng cường độ', () => {
    const r = evaluate(s(4, 1, 'easy'), base);
    expect(r.ruleId).toBe('R5_PROGRESS');
    expect(r.params.repsMultiplier).toBe(1.1);
    expect(r.params.restSeconds).toBe(15);
    expect(r.params.step).toBe(1);
    expect(r.message).toContain('4/4');
  });

  test('R1: đã ở bậc cao -> lên trình độ, đặt lại cường độ', () => {
    const r = evaluate(s(4, 1, 'easy'), { ...base, step: 2, repsMultiplier: 1.21, restSeconds: 10 });
    expect(r.ruleId).toBe('R1_LEVEL_UP');
    expect(r.params.level).toBe(2);
    expect(r.params.repsMultiplier).toBe(1);
    expect(r.params.restSeconds).toBe(20);
    expect(r.message).toContain('Trung bình');
  });

  test('Tuần đầu thấy khó -> chỉ theo dõi (R6_WATCH), chưa giảm', () => {
    const r = evaluate(s(4, 0.9, 'hard'), { ...base, step: 2 });
    expect(r.ruleId).toBe('R6_WATCH');
    expect(r.params.badWeeks).toBe(1);
    expect(r.params.repsMultiplier).toBe(1);
  });

  test('R2: tuần thứ 2 liên tiếp thấy khó -> giảm cường độ', () => {
    const r = evaluate(s(4, 0.9, 'hard'), { ...base, step: 2, badWeeks: 1 });
    expect(r.params.badWeeks).toBe(0);
    expect(r.ruleId).toBe('R2_TOO_HARD');
    expect(r.params.repsMultiplier).toBe(0.9);
    expect(r.params.restSeconds).toBe(30);
  });

  test('R3: bỏ nhiều buổi -> rút ngắn thời gian', () => {
    const r = evaluate(s(1, 0.8, 'ok'), base);
    expect(r.ruleId).toBe('R3_LOW_ADHERENCE');
    expect(r.params.minutesPerSession).toBe(20);
  });

  test('R4: 2 tuần liên tiếp hoàn thành ít -> giảm khối lượng', () => {
    expect(evaluate(s(3, 0.5, 'ok'), base).ruleId).toBe('R6_WATCH');
    const r = evaluate(s(3, 0.5, 'ok'), { ...base, badWeeks: 1 });
    expect(r.ruleId).toBe('R4_LOW_COMPLETION');
    expect(r.params.repsMultiplier).toBe(0.85);
  });

  test('Tuần tốt trở lại thì xóa bộ đếm tuần chưa tốt', () => {
    const r = evaluate(s(4, 1, 'easy'), { ...base, badWeeks: 1 });
    expect(r.ruleId).toBe('R5_PROGRESS');
    expect(r.params.badWeeks).toBe(0);
  });

  test('R7: còn lại -> giữ nguyên', () => {
    const r = evaluate(s(3, 0.85, 'ok'), base);
    expect(r.ruleId).toBe('R7_KEEP');
    expect(r.changes).toEqual({});
  });

  test('không vượt giới hạn trình độ 3', () => {
    const r = evaluate(s(4, 1, 'easy'), { ...base, level: 3, step: 3 });
    expect(r.params.level).toBe(3);
  });
});
