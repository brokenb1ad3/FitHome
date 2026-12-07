const w = require('../src/services/weekService');

const DAY = 86400000;
// 2026-11-23 là Thứ 2. Hôm nay giả định là Thứ 5 (26/11).
const MON = new Date(2026, 10, 23, 0, 0, 0);
const at = (dayOffset, hour = 18) => new Date(MON.getTime() + dayOffset * DAY + hour * 3600000);
const NOW = at(3, 13); // Thứ 5, 13:00

const prog = (id, startedAt, days) => ({ _id: id, startedAt, days: days.map((d) => ({ dayOfWeek: d })) });
let n = 0;
const sess = (programId, dayOfWeek, date, completionRate = 1) => ({ _id: `s${++n}`, programId, dayOfWeek, date, completionRate });

const P6 = prog('p6', at(-30), [1, 2, 3, 4, 5, 6]); // T2..T7

describe('classifySessions + weekStatus', () => {
  test('đúng ngày, tập trước, tập bù, tập thêm', () => {
    const s1 = sess('p6', 1, at(0)); // T2 tập buổi T2: đúng ngày
    const s2 = sess('p6', 2, at(3)); // T5 tập buổi T3: tập bù
    const s3 = sess('p6', 5, at(3)); // T5 tập buổi T6: tập trước
    const s4 = sess('p6', 1, at(3), 0.5); // T5 tập lại buổi T2 (kém hơn): tập thêm
    const cls = w.classifySessions([s1, s2, s3, s4], [P6], NOW);
    expect(cls.get('s1').category).toBe('on_time');
    expect(cls.get(s2._id).category).toBe('makeup');
    expect(cls.get(s3._id).category).toBe('early');
    expect(cls.get(s4._id).category).toBe('extra');

    const st = w.weekStatus([s1, s2, s3, s4], [P6], P6, NOW);
    expect([...st.completed].sort()).toEqual([1, 2, 5]);
    expect(st.extra).toBe(1);
    expect(st.planned).toBe(6);
    expect(st.missed).toEqual([3]); // T4 bỏ lỡ
    expect(st.next).toEqual({ dayOfWeek: 4, inDays: 0, isToday: true }); // hôm nay T5 chưa tập
    expect(st.doneToday).toBe(false);
  });

  test('tập 2 lần cùng một buổi: lần tốt hơn được tính', () => {
    const a = sess('p6', 4, at(3, 8), 0.6);
    const b = sess('p6', 4, at(3, 19), 1);
    const cls = w.classifySessions([a, b], [P6], NOW);
    expect(cls.get(a._id).category).toBe('extra');
    expect(cls.get(b._id).category).toBe('on_time');
  });

  test('tập trước buổi T6 thì buổi tiếp theo là T7, không gợi ý lại T6', () => {
    const t5 = sess('p6', 4, at(3));
    const t6early = sess('p6', 5, at(3, 20));
    const st = w.weekStatus([t5, t6early], [P6], P6, at(3, 21));
    expect(st.doneToday).toBe(true);
    expect(st.next).toEqual({ dayOfWeek: 6, inDays: 2, isToday: false });
  });

  test('đổi mục tiêu giữa tuần: buổi chương trình cũ tính theo thứ đã tập', () => {
    const OLD = prog('old', at(-30), [1, 3, 5, 7]);
    const NEW = prog('new', at(3, 10), [1, 2, 3, 4, 5, 6]);
    const mon = sess('old', 1, at(0)); // T2 (chương trình cũ)
    const sunOld = sess('old', 7, at(-1)); // CN tuần trước, thuộc tuần trước
    const thuNew = sess('new', 4, at(3, 12)); // T5 sau khi đổi
    const st = w.weekStatus([sunOld, mon, thuNew], [OLD, NEW], NEW, NOW);
    expect([...st.completed].sort()).toEqual([1, 4]);
    expect(st.planned).toBe(6);
  });

  test('sang tuần mới thì không còn buổi bỏ lỡ của tuần trước', () => {
    const st = w.weekStatus([], [P6], P6, at(7, 9)); // Thứ 2 tuần sau
    expect(st.missed).toEqual([]);
    expect(st.next.isToday).toBe(true);
  });

  test('tập hết lịch tuần thì buổi tiếp theo là buổi đầu tuần sau', () => {
    const P2 = prog('p2', at(-30), [1, 3]);
    const st = w.weekStatus([sess('p2', 1, at(0)), sess('p2', 3, at(2))], [P2], P2, NOW);
    expect(st.next).toEqual({ dayOfWeek: 1, inDays: 4, isToday: false });
  });
});

describe('computeStreak (chỉ tính tập đúng ngày)', () => {
  test('tập đúng ngày liên tiếp', () => {
    const list = [0, 1, 2].map((d) => sess('p6', d + 1, at(d)));
    expect(w.computeStreak(list, [P6], NOW)).toBe(3); // T2, T3, T4; hôm nay T5 chưa tập không làm đứt
  });

  test('tập bù không nối lại chuỗi', () => {
    const list = [sess('p6', 1, at(0)), sess('p6', 2, at(2)), sess('p6', 3, at(2, 20))]; // T3 bỏ, T4 tập bù T3 + tập T4
    expect(w.computeStreak(list, [P6], NOW)).toBe(1); // chỉ T4, đứt ở T3
  });

  test('tập trước không được +1', () => {
    const list = [sess('p6', 1, at(0)), sess('p6', 2, at(1)), sess('p6', 3, at(2)), sess('p6', 5, at(3))]; // T5 tập trước buổi T6
    expect(w.computeStreak(list, [P6], NOW)).toBe(3);
    // Sang T6 mà không tập T6 (vì đã tập trước) thì chuỗi đứt ở T5 (T5 không tập đúng buổi T5)
    expect(w.computeStreak(list, [P6], at(5, 9))).toBe(0);
  });

  test('ngày nghỉ không làm đứt chuỗi, đổi chương trình không reset', () => {
    const OLD = prog('old', at(-30), [1, 3, 5]);
    const NEW = prog('new', at(3, 10), [1, 2, 3, 4, 5, 6]);
    const list = [
      sess('old', 3, at(-5)), sess('old', 5, at(-3)), // T4, T6 tuần trước (T7, CN là ngày nghỉ)
      sess('old', 1, at(0)), sess('old', 3, at(2)), // T2, T4 tuần này (T3 là ngày nghỉ của lịch cũ)
      sess('new', 4, at(3, 12)), // T5 sau khi đổi sang lịch mới
    ];
    expect(w.computeStreak(list, [OLD, NEW], NOW)).toBe(5);
  });
});

describe('dedupeForRules', () => {
  test('mỗi buổi trong tuần chỉ giữ lần tốt nhất', () => {
    const list = w.dedupeForRules([sess('p6', 1, at(0), 0.5), sess('p6', 1, at(0, 20), 1), sess('p6', 2, at(1), 0.8)]);
    expect(list).toHaveLength(2);
    expect(list.find((x) => x.dayOfWeek === 1).completionRate).toBe(1);
  });
});
