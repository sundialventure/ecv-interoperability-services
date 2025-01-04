package com.ecobank.integration.fwa.cv.interoperability.payer.configuration;

import lombok.extern.slf4j.Slf4j;
import org.apache.camel.CamelContext;
import org.apache.camel.component.reactive.streams.ReactiveStreamsComponent;
import org.apache.camel.impl.DefaultCamelContext;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class CamelConfiguration {

    public CamelConfiguration(){
        CamelContext context = new DefaultCamelContext();
        ReactiveStreamsComponent reactiveStreams = new ReactiveStreamsComponent();
        context.addComponent("reactive-streams", reactiveStreams);
    }
}
