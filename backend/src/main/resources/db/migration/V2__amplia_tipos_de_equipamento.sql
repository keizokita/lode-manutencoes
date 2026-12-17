-- Novos tipos do contexto de poços artesianos (D-065)
ALTER TABLE equipamento DROP CONSTRAINT ck_equipamento_tipo;

ALTER TABLE equipamento ADD CONSTRAINT ck_equipamento_tipo
    CHECK (tipo IN ('BOMBA', 'PAINEL', 'TUBULACAO', 'RESERVATORIO', 'VALVULA', 'FILTRO', 'HIDROMETRO', 'SENSOR_NIVEL'));
