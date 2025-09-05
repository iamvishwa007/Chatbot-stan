package com.stanchat.llm;

import java.util.Map;

public interface LLMClient {
    String generate(String prompt, Map<String,Object> options) throws Exception;
}
