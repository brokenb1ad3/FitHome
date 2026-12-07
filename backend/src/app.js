const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
const { requireAuth } = require('./middleware/auth');

const app = express();
app.use(cors());
app.use(express.json());
if (process.env.NODE_ENV !== 'test') app.use(morgan('dev'));

app.get('/api/health', (req, res) => res.json({ ok: true }));
app.use('/api/auth', require('./routes/auth'));
app.use('/api/me', requireAuth, require('./routes/me'));
app.use('/api/exercises', requireAuth, require('./routes/exercises'));
app.use('/api/programs', requireAuth, require('./routes/programs'));
app.use('/api/sessions', requireAuth, require('./routes/sessions'));
app.use('/api/progress', requireAuth, require('./routes/progress'));
app.use('/api/debug', requireAuth, require('./routes/debug'));

app.use((req, res) => res.status(404).json({ message: 'Không tìm thấy đường dẫn' }));
// eslint-disable-next-line no-unused-vars
app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ message: 'Lỗi máy chủ, thử lại sau' });
});

module.exports = app;
