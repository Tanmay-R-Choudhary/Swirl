package com.example.swirl.log;

import com.example.swirl.serializer.PolledLogMessageSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = PolledLogMessageSerializer.class)
public record PolledLogMessage(int offset, int msg) {
}
