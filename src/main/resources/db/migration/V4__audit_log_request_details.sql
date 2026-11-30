-- R5 (logs de uso): IP do cliente, query string, headers e payload da requisição.
-- Colunas opcionais: os registros de auditoria existentes são preservados com NULL.
-- Headers e payload são gravados já sanitizados (sem senhas, tokens, cookies ou credenciais).
-- IF NOT EXISTS: em bancos de desenvolvimento o Hibernate (strategy=update) pode já ter criado as colunas.
ALTER TABLE tbaudit_log ADD COLUMN IF NOT EXISTS client_ip       VARCHAR(45);
ALTER TABLE tbaudit_log ADD COLUMN IF NOT EXISTS query_string    VARCHAR(2048);
ALTER TABLE tbaudit_log ADD COLUMN IF NOT EXISTS request_headers TEXT;
ALTER TABLE tbaudit_log ADD COLUMN IF NOT EXISTS request_payload TEXT;

CREATE INDEX IF NOT EXISTS idx_audit_log_client_ip
    ON tbaudit_log (client_ip, accessed_at DESC);
