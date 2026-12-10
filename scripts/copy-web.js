const fs = require('fs');
const path = require('path');
fs.mkdirSync('www', { recursive: true });
for (const file of ['index.html', 'icon.svg']) {
  fs.copyFileSync(file, path.join('www', file));
}
