-- 预约参观不需要绑定具体文物，将artifact_id改为可空
ALTER TABLE appointment DROP FOREIGN KEY fk_appointment_artifact;
ALTER TABLE appointment MODIFY COLUMN artifact_id bigint NULL COMMENT '文物ID（参观预约可为空）';
