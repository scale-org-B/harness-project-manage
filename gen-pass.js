// 简单的密码生成脚本
// 使用Hutool BCrypt生成兼容的hash
var crypto = require('crypto');

// 生成简单的密码hash（使用Node.js内建的crypto）
var password = 'admin123';
var salt = crypto.randomBytes(16).toString('hex');
var hash = crypto.pbkdf2Sync(password, salt, 1000, 64, 'sha512').toString('hex');
console.log('Password:', password);
console.log('Hash:', hash);
console.log('Salt:', salt);
