-- ============================================
-- Sample Seed Data
-- Password: demo123 (BCrypt hash)
-- ============================================

USE jobtracker;

-- Demo user (password: password123)
INSERT INTO users (name, email, password) VALUES
('John Doe', 'john@example.com', '$2a$10$n6/6fKHPiBqjAIEK5/Mi6OgYCeK20.GlSP/EiKu8f/4tlG8wNVaCu');

-- Sample applications
INSERT INTO applications (user_id, company_name, job_role, location, platform, application_date, status, follow_up_date, recruiter_feedback, sentiment_result, notes) VALUES
(1, 'Google', 'Software Engineer', 'Mountain View, CA', 'LinkedIn', '2026-02-15', 'Interview Scheduled', '2026-03-15', 'We were impressed with your profile and would like to schedule a technical interview.', 'Positive', 'Received callback within 3 days'),
(1, 'Microsoft', 'Full Stack Developer', 'Redmond, WA', 'Company Website', '2026-02-20', 'Applied', '2026-03-12', NULL, NULL, 'Applied through referral'),
(1, 'Amazon', 'Backend Engineer', 'Seattle, WA', 'LinkedIn', '2026-02-25', 'Rejected', NULL, 'We appreciated your interest but have decided to move forward with other candidates.', 'Negative', 'Got rejection after 2 weeks'),
(1, 'Meta', 'React Developer', 'Menlo Park, CA', 'Indeed', '2026-03-01', 'Applied', '2026-03-20', NULL, NULL, 'Position looks interesting'),
(1, 'Apple', 'iOS Engineer', 'Cupertino, CA', 'LinkedIn', '2026-03-02', 'Offer Received', NULL, 'We are pleased to extend an offer for the iOS Engineer position. Your technical skills and culture fit were outstanding.', 'Positive', 'Great offer received!'),
(1, 'Netflix', 'Senior Developer', 'Los Gatos, CA', 'Company Website', '2026-03-03', 'Interview Scheduled', '2026-03-18', 'Your resume stood out. Let us set up a call to discuss the role further.', 'Positive', 'Phone screen scheduled'),
(1, 'Spotify', 'Data Engineer', 'Stockholm, Sweden', 'LinkedIn', '2026-03-04', 'Applied', '2026-03-25', NULL, NULL, 'Remote position available'),
(1, 'Twitter', 'Platform Engineer', 'San Francisco, CA', 'AngelList', '2026-03-05', 'Rejected', NULL, 'Thank you for your application. Unfortunately, we will not be moving forward at this time.', 'Negative', 'Very competitive role'),
(1, 'Stripe', 'Backend Developer', 'San Francisco, CA', 'Company Website', '2026-03-06', 'Applied', '2026-03-22', NULL, NULL, 'Exciting fintech opportunity'),
(1, 'Airbnb', 'Software Engineer', 'San Francisco, CA', 'LinkedIn', '2026-03-07', 'Interview Scheduled', '2026-03-16', 'We were impressed with your profile but need to learn more about your system design experience.', 'Neutral', 'System design round pending');

-- Sample resumes
INSERT INTO resumes (user_id, resume_name, file_path, version) VALUES
(1, 'Software Engineer Resume', '/uploads/resumes/john_se_resume_v1.pdf', 1),
(1, 'Software Engineer Resume', '/uploads/resumes/john_se_resume_v2.pdf', 2),
(1, 'Full Stack Developer Resume', '/uploads/resumes/john_fsd_resume_v1.pdf', 1);

-- Sample weekly report
INSERT INTO weekly_reports (user_id, week_start, week_end, total_applications, interviews_scheduled, rejections, offers_received, interview_conversion_rate) VALUES
(1, '2026-03-01', '2026-03-07', 6, 2, 1, 1, 33.33);

-- Sample feedback insights (For AI Insights Page)
INSERT INTO feedback_insights (application_id, analyzed_at, polarity, subjectivity, sentiment_label, extracted_weaknesses, extracted_strengths, improvement_areas) VALUES
(1, '2026-02-16 10:00:00', 0.8, 0.6, 'Positive', '["System Design", "System Design"]', '["DSA", "DSA", "Behavioral"]', '["Review distributed systems prior to technical round"]'),
(3, '2026-02-26 14:00:00', -0.5, 0.7, 'Negative', '["System Design", "System Design", "DSA"]', '[]', '["Focus on scaling strategies"]'),
(5, '2026-03-03 09:30:00', 0.9, 0.8, 'Positive', '[]', '["Domain Knowledge", "Domain Knowledge", "Cultural Fit", "Cultural Fit", "Cultural Fit"]', '[]'),
(6, '2026-03-04 11:15:00', 0.7, 0.5, 'Positive', '[]', '["Communication", "Behavioral"]', '[]'),
(8, '2026-03-06 16:45:00', -0.6, 0.6, 'Negative', '["Domain Knowledge", "Communication"]', '[]', '["Enhance system architecture knowledge"]'),
(10, '2026-03-08 10:20:00', 0.1, 0.4, 'Neutral', '["System Design"]', '["DSA"]', '["Need to study system design patterns"]');
