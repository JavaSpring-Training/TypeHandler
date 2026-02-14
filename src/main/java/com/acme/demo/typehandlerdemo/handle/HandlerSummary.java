package com.acme.demo.typehandlerdemo.handle;

import java.util.List;

public interface HandlerSummary {

    /**
     * The stable handler list for this handler group.
     */
    List<? extends SupportsType<?>> getHandlers();

    default String toJson() {
        return HandlerSerializer.toJson(getHandlers());
    }

}
