package com.edtech.edtechplatform.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "subSection")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubSection {
    @Id
    private ObjectId id;

    private String title;
    private String timeDuration;
    private String description;
    private String videoUrl;
}
