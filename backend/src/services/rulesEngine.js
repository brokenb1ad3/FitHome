/**
 * Bộ máy luật (rule-based) điều chỉnh chương trình tập. Hàm thuần, không đụng database.
 * Luật được khai báo trong data/rules.json, nên có thể sửa luật mà không cần sửa code.
 */
const RULESET = require('../data/rules.json');
const { LEVEL_PARAMS } = require('../data/templates');

const OPS = {
  '>=': (a, b) => a >= b,
  '>': (a, b) => a > b,
  '<=': (a, b) => a <= b,
  '<': (a, b) => a < b,
  '==': (a, b) => a === b,
};

const MIN_REST = 10;
const MAX_REST = 90;
const MIN_MULT = 0.6;
const MAX_MULT = 1.6;
const MAX_STEP = 3;

/**
 * Tính chỉ số từ các buổi tập trong khoảng thời gian xét.
 * @param {Array} sessions các buổi tập {completionRate, feeling}
 * @param {object} params tham số chương trình hiện tại
 * @param {number} weeks số tuần của khoảng xét
 */
function computeMetrics(sessions, params, weeks = 1) {
  const planned = Math.max(1, Math.round(params.daysPerWeek * weeks));
  const n = sessions.length;
  const avg = n ? sessions.reduce((s, x) => s + (x.completionRate || 0), 0) / n : 0;
  const easy = sessions.filter((s) => s.feeling === 'easy').length;
  const hard = sessions.filter((s) => s.feeling === 'hard').length;
  return {
    sessions: n,
    planned,
    adherence: Math.round((n / planned) * 100) / 100,
    avgCompletion: Math.round(avg * 100) / 100,
    easyRatio: n ? Math.round((easy / n) * 100) / 100 : 0,
    hardRatio: n ? Math.round((hard / n) * 100) / 100 : 0,
    easyCount: easy,
    hardCount: hard,
    step: params.step || 0,
    badWeeks: isBadWeek(n, avg, hard) ? (params.badWeeks || 0) + 1 : 0,
    level: params.level,
    minutesPerSession: params.minutesPerSession,
  };
}

/** Tuần chưa tốt: thấy khó ở ít nhất một nửa số buổi (tối thiểu 2 buổi), hoặc hoàn thành trung bình dưới 60%. */
function isBadWeek(n, avgCompletion, hardCount) {
  if (!n) return false;
  return (n >= 2 && hardCount / n >= 0.5) || avgCompletion < 0.6;
}

function matches(rule, metrics) {
  return rule.when.every(([metric, op, value]) => OPS[op](metrics[metric], value));
}

function applyThen(then, params, metrics) {
  const p = { ...params, badWeeks: then.resetBadWeeks ? 0 : metrics.badWeeks };
  const round2 = (x) => Math.round(x * 100) / 100;
  if (then.levelDelta) p.level = Math.min(3, Math.max(1, p.level + then.levelDelta));
  if (then.resetIntensity) {
    p.repsMultiplier = 1;
    p.step = 0;
    p.restSeconds = params.baseRestSeconds ?? p.restSeconds;
  }
  if (then.repsFactor) p.repsMultiplier = round2(Math.min(MAX_MULT, Math.max(MIN_MULT, (p.repsMultiplier || 1) * then.repsFactor)));
  if (then.restDelta) p.restSeconds = Math.min(MAX_REST, Math.max(MIN_REST, (p.restSeconds || 30) + then.restDelta));
  if (then.stepDelta) p.step = Math.min(MAX_STEP, Math.max(0, (p.step || 0) + then.stepDelta));
  if (then.minutesDelta) p.minutesPerSession = Math.max(15, p.minutesPerSession + then.minutesDelta);
  return p;
}

function fill(template, values) {
  return template.replace(/\{(\w+)\}/g, (_, k) => (values[k] !== undefined ? values[k] : `{${k}}`));
}

/**
 * Đánh giá luật và trả về tham số mới cùng lời giải thích.
 * @returns {{rule, metrics, params, changes, message, title}}
 */
function evaluate(sessions, params, weeks = 1, ruleset = RULESET) {
  const metrics = computeMetrics(sessions, params, weeks);
  const rules = [...ruleset.rules].sort((a, b) => a.priority - b.priority);
  const rule = rules.find((r) => matches(r, metrics));
  const next = applyThen(rule.then, params, metrics);

  const changes = {};
  for (const k of ['level', 'repsMultiplier', 'restSeconds', 'step', 'minutesPerSession']) {
    if (next[k] !== params[k]) changes[k] = { from: params[k], to: next[k] };
  }

  const message = fill(rule.message, {
    ...metrics,
    avgCompletionPct: Math.round(metrics.avgCompletion * 100),
    newLevelName: (LEVEL_PARAMS[next.level] || {}).name,
    newMinutes: next.minutesPerSession,
  });

  return { ruleId: rule.id, title: rule.title, metrics, params: next, changes, message };
}

module.exports = { evaluate, computeMetrics, RULESET };
