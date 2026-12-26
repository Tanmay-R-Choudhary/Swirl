package com.example.swirl.serializer;

import java.io.IOException;

import com.example.swirl.log.PolledLogMessage;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class PolledLogMessageSerializer extends StdSerializer<PolledLogMessage> {

	public PolledLogMessageSerializer() {
		this(null);
	}

	public PolledLogMessageSerializer(Class<PolledLogMessage> t) {
		super(t);
	}

	@Override
	public void serialize(
			PolledLogMessage value, JsonGenerator jgen, SerializerProvider provider)
			throws IOException, JsonProcessingException {
		jgen.writeStartArray();
		jgen.writeNumber(value.offset());
		jgen.writeNumber(value.msg());
		jgen.writeEndArray();
	}
}
