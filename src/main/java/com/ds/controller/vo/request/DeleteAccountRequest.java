package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Wrapper around the array the frontend sends to deleteAccount:
 *   [ { userId, userLoginId }, ... ]
 *
 * Spring needs a request body object to bind to; we use {@code items} as the
 * field but the controller method also accepts the raw array directly to
 * avoid forcing the frontend to change shape.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteAccountRequest {
    private List<Item> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long userId;
        private String userLoginId;
    }
}
