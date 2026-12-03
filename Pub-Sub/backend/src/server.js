const express = require('express');
const cors = require('cors');

const userRoutes = require('./routes/userRoutes');

// Register both subscribers before accepting requests.
require('./services/emailService');
require('./services/auditService');

const app = express();

app.use(cors());
app.use(express.json());

app.get('/', (req, res) => {
  res.json({ message: 'Pub-Sub User Registration API is running.' });
});

app.use('/api', userRoutes);

const PORT = 5000;

app.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`);
});
