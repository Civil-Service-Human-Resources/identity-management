CREATE TABLE required_learning_reminder_organisations
(
    id                         INT PRIMARY KEY AUTO_INCREMENT,
    job_execution_id           INT NOT NULL,
    organisation_id            INT NOT NULL,
    processed_job_execution_id INT,

    CONSTRAINT fk_rl_job_execution FOREIGN KEY (job_execution_id) REFERENCES job_executions (id),
    CONSTRAINT fk_rl_processed_job_execution FOREIGN KEY (processed_job_execution_id) REFERENCES job_executions (id)
);


CREATE TABLE required_learning_reminder_courses
(
    id                    INT PRIMARY KEY AUTO_INCREMENT,
    course_id             VARCHAR(50)  NOT NULL,
    course_title          VARCHAR(255) NOT NULL,
    learning_period_start DATETIME     NOT NULL,
    days_to_deadline      INT          NOT NULL,

    CONSTRAINT uk_rl_organisation_unit_actions UNIQUE (course_id, learning_period_start,
                                                       days_to_deadline)
);

CREATE TABLE required_learning_reminder_mandated_learning
(
    id              INT PRIMARY KEY AUTO_INCREMENT,
    organisation_id INT NOT NULL,
    course_id       INT NOT NULL,
    CONSTRAINT fk_rl_reminder_mandated_learning_organisation_id FOREIGN KEY (organisation_id) REFERENCES required_learning_reminder_organisations (id),
    CONSTRAINT fk_rl_reminder_mandated_learning_course_id FOREIGN KEY (course_id) REFERENCES required_learning_reminder_courses (id)
);

CREATE TABLE required_learning_proposed_reminders
(
    id                       INT PRIMARY KEY AUTO_INCREMENT,
    reminder_organisation_id INT          NOT NULL,
    user_uid                 VARCHAR(255) NOT NULL,

    CONSTRAINT fk_rl_organisation_unit_action FOREIGN KEY (reminder_organisation_id) REFERENCES required_learning_reminder_organisations (id)
);

CREATE TABLE required_learning_reminder_notifications
(
    id                  INT PRIMARY KEY AUTO_INCREMENT,
    job_notification_id INT         NOT NULL,
    course_id           VARCHAR(50) NOT NULL,

    CONSTRAINT fk_rl_job_notification FOREIGN KEY (job_notification_id) REFERENCES job_notifications (id),
    CONSTRAINT uk_notification_course UNIQUE (job_notification_id, course_id)
);

INSERT INTO jobs (job_name)
VALUES ('REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES'),
       ('REQUIRED_LEARNING_NOTIFICATION_FIND_USERS'),
       ('REQUIRED_LEARNING_NOTIFICATION_SEND_NOTIFICATIONS');
