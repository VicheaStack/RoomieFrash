-- KEYS[1]: The unique rate limit key for the client (e.g., "rate_limit:user123")
-- ARGV[1]: Max bucket capacity (integer)
-- ARGV[2]: Refill rate per second (number/float)
-- ARGV[3]: Current epoch timestamp in seconds (integer)
-- ARGV[4]: Requested tokens (usually 1)

local key = KEYS[1]
local max_tokens = tonumber(ARGV[1])
local refill_rate = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local requested = tonumber(ARGV[4])

-- Retrieve current bucket state
local last_tokens = tonumber(redis.call('HGET', key, 'tokens'))
local last_updated = tonumber(redis.call('HGET', key, 'last_updated'))

-- If client is new, fill the bucket completely
if last_tokens == nil then
    last_tokens = max_tokens
    last_updated = now
end

-- Calculate tokens to add based on time passed
local delta = math.max(0, now - last_updated)
local tokens_to_add = delta * refill_rate
local current_tokens = math.min(max_tokens, last_tokens + tokens_to_add)

-- Evaluate rate limit request
if current_tokens >= requested then
    current_tokens = current_tokens - requested
    redis.call('HSET', key, 'tokens', current_tokens, 'last_updated', now)
    redis.call('EXPIRE', key, 3600) -- Automatic 1-hour TTL cleanup
    return 1 -- Request Allowed
else
    redis.call('HSET', key, 'tokens', current_tokens, 'last_updated', now)
    return 0 -- Request Denied
end
