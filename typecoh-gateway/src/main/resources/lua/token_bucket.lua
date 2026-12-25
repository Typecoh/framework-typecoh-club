-- Redis 令牌桶：返回 {是否允许(1/0), 建议等待毫秒}
local key = KEYS[1]
local rate = tonumber(ARGV[1])       -- 每秒补充令牌数
local capacity = tonumber(ARGV[2])   -- 桶容量（瞬时突发上限）
local now = tonumber(ARGV[3])        -- 当前毫秒时间戳
local requested = tonumber(ARGV[4])  -- 本次消耗令牌数

local tokens_key = key .. ':tokens'
local ts_key = key .. ':ts'
local tokens = tonumber(redis.call('get', tokens_key))
local last_ts = tonumber(redis.call('get', ts_key))
if tokens == nil then tokens = capacity end
if last_ts == nil then last_ts = now end

local delta = math.max(0, now - last_ts)
local filled = math.min(capacity, tokens + (delta / 1000) * rate)
local allowed = filled >= requested
local new_tokens = filled
local retry_after = 0
if allowed then
    new_tokens = filled - requested
else
    retry_after = math.ceil(((requested - filled) / rate) * 1000)
end

local ttl = math.floor((capacity / rate) * 2 * 1000)
if ttl < 1000 then ttl = 1000 end
redis.call('psetex', tokens_key, ttl, tostring(new_tokens))
redis.call('psetex', ts_key, ttl, tostring(now))
return {allowed and 1 or 0, retry_after}
