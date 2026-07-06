package com.example.meattracebackend.vo;

import java.util.List;

public record TraceDetailResponse(
        String code,
        String product,
        Summary summary,
        List<TimelineItem> timeline
) {
    public record Summary(String retail, String price, String shelfLife, String result) {
    }

    public record TimelineItem(String stage, String company, String batch, String time, String info) {
    }
}
