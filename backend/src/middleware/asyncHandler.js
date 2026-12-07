// Bắt lỗi của route async và chuyển cho error handler của Express
module.exports = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);
