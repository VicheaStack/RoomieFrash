-- =====================================================
-- V2: Align existing snake_case columns to the camelCase
-- names that the current JPA entities expect.
-- This keeps the Java code unchanged.
-- =====================================================

-- ====================== USERS ========================
ALTER TABLE users RENAME COLUMN first_name        TO "firstName";
ALTER TABLE users RENAME COLUMN last_name         TO "lastName";
ALTER TABLE users RENAME COLUMN provider_id       TO "providerId";
ALTER TABLE users RENAME COLUMN phone_number      TO "phoneNumber";
ALTER TABLE users RENAME COLUMN profile_photo_url TO "profilePhotoUrl";
ALTER TABLE users RENAME COLUMN is_verified       TO "isVerified";
ALTER TABLE users RENAME COLUMN is_active         TO "isActive";
ALTER TABLE users RENAME COLUMN last_login        TO "lastLogin";
ALTER TABLE users RENAME COLUMN created_at        TO "createdAt";
ALTER TABLE users RENAME COLUMN updated_at        TO "updatedAt";

-- ====================== ROOMS ========================
ALTER TABLE rooms RENAME COLUMN room_type            TO "roomType";
ALTER TABLE rooms RENAME COLUMN size_sqft            TO "sizeSqft";
ALTER TABLE rooms RENAME COLUMN max_occupancy        TO "maxOccupancy";
ALTER TABLE rooms RENAME COLUMN has_private_bathroom TO "hasPrivateBathroom";
ALTER TABLE rooms RENAME COLUMN is_furnished         TO "isFurnished";
ALTER TABLE rooms RENAME COLUMN is_verified          TO "isVerified";
ALTER TABLE rooms RENAME COLUMN total_views          TO "totalViews";
ALTER TABLE rooms RENAME COLUMN total_bookings       TO "totalBookings";
ALTER TABLE rooms RENAME COLUMN average_rating       TO "averageRating";
ALTER TABLE rooms RENAME COLUMN created_at           TO "createdAt";
ALTER TABLE rooms RENAME COLUMN updated_at           TO "updatedAt";
-- note: price_per_night stays as-is because the entity already uses @Column(name = "price_per_night")

-- ====================== BOOKINGS =====================
ALTER TABLE bookings RENAME COLUMN start_date         TO "startDate";
ALTER TABLE bookings RENAME COLUMN end_date           TO "endDate";
ALTER TABLE bookings RENAME COLUMN total_nights       TO "totalNights";
ALTER TABLE bookings RENAME COLUMN price_per_night    TO "pricePerNight";
ALTER TABLE bookings RENAME COLUMN total_amount       TO "totalAmount";
ALTER TABLE bookings RENAME COLUMN special_requests   TO "specialRequests";
ALTER TABLE bookings RENAME COLUMN cancellation_reason TO "cancellationReason";
ALTER TABLE bookings RENAME COLUMN cancelled_at       TO "cancelledAt";
ALTER TABLE bookings RENAME COLUMN created_at         TO "createdAt";
ALTER TABLE bookings RENAME COLUMN updated_at         TO "updatedAt";

-- ====================== PHOTOS =======================
ALTER TABLE photos RENAME COLUMN photo_url     TO "photoUrl";
ALTER TABLE photos RENAME COLUMN is_primary    TO "isPrimary";
ALTER TABLE photos RENAME COLUMN display_order TO "displayOrder";
ALTER TABLE photos RENAME COLUMN uploaded_at   TO "uploadedAt";

-- ====================== AMENITIES ====================
ALTER TABLE amenities RENAME COLUMN icon_class  TO "iconClass";
ALTER TABLE amenities RENAME COLUMN is_active   TO "isActive";
ALTER TABLE amenities RENAME COLUMN created_at  TO "createdAt";

-- ====================== OWNER_PROFILES ===============
ALTER TABLE owner_profiles RENAME COLUMN total_listings TO "totalListings";
ALTER TABLE owner_profiles RENAME COLUMN rating_count   TO "ratingCount";
ALTER TABLE owner_profiles RENAME COLUMN total_rating   TO "totalRating";

-- ====================== ADMIN_PROFILES ===============
ALTER TABLE admin_profiles RENAME COLUMN last_login TO "lastLogin";

-- ====================== CONVERSATIONS ================
ALTER TABLE conversations RENAME COLUMN created_at TO "createdAt";

-- ====================== MESSAGES =====================
ALTER TABLE messages RENAME COLUMN message_text TO "messageText";
ALTER TABLE messages RENAME COLUMN is_read      TO "isRead";
ALTER TABLE messages RENAME COLUMN created_at   TO "createdAt";

-- ====================== NOTIFICATIONS ================
ALTER TABLE notifications RENAME COLUMN is_read    TO "isRead";
ALTER TABLE notifications RENAME COLUMN read_at    TO "readAt";
ALTER TABLE notifications RENAME COLUMN action_url TO "actionUrl";
ALTER TABLE notifications RENAME COLUMN created_at TO "createdAt";

-- ====================== PAYMENTS =====================
ALTER TABLE payments RENAME COLUMN payment_method   TO "paymentMethod";
ALTER TABLE payments RENAME COLUMN transaction_id   TO "transactionId";
ALTER TABLE payments RENAME COLUMN gateway_response TO "gatewayResponse";
ALTER TABLE payments RENAME COLUMN receipt_url      TO "receiptUrl";
ALTER TABLE payments RENAME COLUMN paid_at          TO "paidAt";
ALTER TABLE payments RENAME COLUMN refunded_at      TO "refundedAt";
ALTER TABLE payments RENAME COLUMN created_at       TO "createdAt";

-- ====================== REVIEWS ======================
ALTER TABLE reviews RENAME COLUMN owner_response TO "ownerResponse";
ALTER TABLE reviews RENAME COLUMN is_verified    TO "isVerified";
ALTER TABLE reviews RENAME COLUMN is_flagged     TO "isFlagged";
ALTER TABLE reviews RENAME COLUMN flag_reason    TO "flagReason";
ALTER TABLE reviews RENAME COLUMN helpful_count  TO "helpfulCount";
ALTER TABLE reviews RENAME COLUMN created_at     TO "createdAt";
ALTER TABLE reviews RENAME COLUMN updated_at     TO "updatedAt";

-- ====================== FAVORITES ====================
ALTER TABLE favorites RENAME COLUMN created_at TO "createdAt";

-- ====================== AUDIT_LOGS ===================
ALTER TABLE audit_logs RENAME COLUMN entity_type TO "entityType";
ALTER TABLE audit_logs RENAME COLUMN entity_id   TO "entityId";
ALTER TABLE audit_logs RENAME COLUMN old_values  TO "oldValues";
ALTER TABLE audit_logs RENAME COLUMN new_values  TO "newValues";
ALTER TABLE audit_logs RENAME COLUMN ip_address  TO "ipAddress";
ALTER TABLE audit_logs RENAME COLUMN user_agent  TO "userAgent";
ALTER TABLE audit_logs RENAME COLUMN created_at  TO "createdAt";

-- ====================== SYSTEM_SETTINGS ==============
ALTER TABLE system_settings RENAME COLUMN setting_key   TO "settingKey";
ALTER TABLE system_settings RENAME COLUMN setting_value TO "settingValue";
ALTER TABLE system_settings RENAME COLUMN data_type     TO "dataType";
ALTER TABLE system_settings RENAME COLUMN is_public     TO "isPublic";
ALTER TABLE system_settings RENAME COLUMN updated_at    TO "updatedAt";
ALTER TABLE system_settings RENAME COLUMN updated_by    TO "updatedBy";