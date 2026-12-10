package com.koda.kodaweekly9.attachments.models;

import org.springframework.core.io.Resource;

public record AttachmentDownload (
    TicketAttachment metaData,
    Resource resource
) {}
