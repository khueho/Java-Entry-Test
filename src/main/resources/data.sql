-- Sample data for Email Management System

-- Insert sample users with company emails and encrypted passwords
-- Password: "123456" encrypted with BCrypt
INSERT INTO users (name, email, password, status, created_at, updated_at) VALUES
('Nguyen Van An', 'an.nguyen@company.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Tran Thi Binh', 'binh.tran@company.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Le Van Cuong', 'cuong.le@yourcompany.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pham Thi Dung', 'dung.pham@company.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'INACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Hoang Van Em', 'em.hoang@yourcompany.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Vo Thi Hoa', 'hoa.vo@company.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRdvabm6OyUt8S8OGi8qzjHkTHW', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample email templates (marked as system templates)
INSERT INTO email_templates (name, subject, body, is_system, created_at) VALUES
('Welcome Email', 'Welcome to Our Platform!', 
'<h1>Welcome to Our Platform!</h1>
<p>Dear User,</p>
<p>Thank you for joining our platform. We''re excited to have you on board!</p>
<h2>Getting Started</h2>
<ul>
  <li>Complete your profile</li>
  <li>Explore our features</li>
  <li>Join our community</li>
</ul>
<p>If you have any questions, feel free to <a href="mailto:support@example.com">contact our support team</a>.</p>
<p>Best regards,<br>
<strong>The Team</strong></p>', 
true, CURRENT_TIMESTAMP),

('Weekly Newsletter', 'Weekly Newsletter - Latest Updates', 
'<h1>Weekly Newsletter</h1>
<p>Here are the latest updates from our team:</p>
<h2>🚀 New Features</h2>
<ul>
  <li>Enhanced email templates with better formatting</li>
  <li>Improved scheduling system</li>
  <li>New dashboard analytics</li>
</ul>
<h2>📢 Announcements</h2>
<p>We''re excited to announce new partnerships and upcoming features that will enhance your experience.</p>
<h2>📊 This Week''s Stats</h2>
<p>Over 1,000 emails sent successfully this week with a 98% delivery rate!</p>
<hr>
<p><small>You received this email because you subscribed to our newsletter.</small></p>', 
true, CURRENT_TIMESTAMP),

('Monthly Report', 'Monthly Summary Report', 
'<h1>Monthly Summary Report</h1>
<p>Month ending: <strong>[[CURRENT_MONTH]]</strong></p>
<h2>📈 Key Metrics</h2>
<ul>
  <li>Total Users: 5,247 (+12% from last month)</li>
  <li>Active Sessions: 15,890 (+8% from last month)</li>
  <li>Customer Satisfaction: 94% (+2% from last month)</li>
</ul>
<h2>✅ Completed Objectives</h2>
<p>✓ Launched new email template system<br>
✓ Improved system performance by 25%<br>
✓ Expanded customer support team</p>
<h2>🎯 Next Month''s Goals</h2>
<p>• Implement advanced analytics<br>
• Launch mobile application<br>
• Expand to international markets</p>
<p>For detailed analytics, visit your <a href="#">dashboard</a>.</p>', 
true, CURRENT_TIMESTAMP),

('Task Reminder', 'Friendly Reminder - Don''t Forget!', 
'<h1>Friendly Reminder</h1>
<p>Hi there!</p>
<p>This is a gentle reminder about <strong>your pending tasks</strong>.</p>
<h2>📅 Upcoming Deadlines</h2>
<ul>
  <li>Project Review - Due in 2 days</li>
  <li>Team Meeting - Tomorrow at 2:00 PM</li>
  <li>Quarterly Report - Due next week</li>
</ul>
<p>Don''t forget to update your progress in the system.</p>
<p>Need help? <a href="mailto:support@example.com">Contact our support team</a>.</p>
<p>Thanks for staying organized!</p>', 
true, CURRENT_TIMESTAMP),

('System Maintenance', 'Scheduled Maintenance Notification', 
'<h1>Scheduled Maintenance Notification</h1>
<p>Dear Users,</p>
<p>We will be performing scheduled maintenance on our systems.</p>
<h2>⏰ Maintenance Schedule</h2>
<ul>
  <li><strong>Date:</strong> This Sunday</li>
  <li><strong>Time:</strong> 2:00 AM - 4:00 AM (UTC)</li>
  <li><strong>Duration:</strong> Approximately 2 hours</li>
</ul>
<h2>🔧 What to Expect</h2>
<p>During this time, you may experience:</p>
<ul>
  <li>Temporary service interruptions</li>
  <li>Slower response times</li>
  <li>Limited access to some features</li>
</ul>
<h2>💡 What We''re Improving</h2>
<p>• Enhanced security measures<br>
• Performance optimizations<br>
• New feature deployments</p>
<p>Thank you for your patience and understanding.</p>
<p>Best regards,<br>
<strong>Technical Team</strong></p>', 
true, CURRENT_TIMESTAMP);

-- Insert sample email schedules
INSERT INTO schedules (template_id, name, type, cron_expression, receiver_email, status, created_at, next_send_at) VALUES
(1, 'Daily Welcome Email', 'DAILY', '0 0 9 * * ?', 'an.nguyen@company.com', 'ACTIVE', CURRENT_TIMESTAMP, DATEADD('DAY', 1, CURRENT_TIMESTAMP)),
(2, 'Weekly Newsletter Distribution', 'WEEKLY', '0 0 9 ? * MON', 'binh.tran@company.com', 'ACTIVE', CURRENT_TIMESTAMP, DATEADD('DAY', 7, CURRENT_TIMESTAMP)),
(3, 'Monthly Report to Managers', 'MONTHLY', '0 0 9 1 * ?', 'cuong.le@yourcompany.com', 'ACTIVE', CURRENT_TIMESTAMP, DATEADD('MONTH', 1, CURRENT_TIMESTAMP)),
(4, 'Daily Task Reminder', 'DAILY', '0 0 8 * * ?', 'em.hoang@yourcompany.com', 'INACTIVE', CURRENT_TIMESTAMP, null),
(5, 'Weekly Maintenance Notice', 'WEEKLY', '0 0 10 ? * FRI', 'hoa.vo@company.com', 'ACTIVE', CURRENT_TIMESTAMP, DATEADD('DAY', 5, CURRENT_TIMESTAMP)),
(1, 'Custom Schedule for VIP User', 'CRON', '0 30 14 * * ?', 'an.nguyen@company.com', 'ACTIVE', CURRENT_TIMESTAMP, DATEADD('HOUR', 2, CURRENT_TIMESTAMP));

-- Note: H2 database syntax used for compatibility
-- In production with other databases, adjust date functions accordingly
