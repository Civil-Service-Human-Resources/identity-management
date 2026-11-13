package uk.gov.cshr.client.cslService.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrganisationalUnitOverview {

    private Long id;
    private String name;
    private String code;
    private String abbreviation;
    private Long parentId;
    private String parentName;
    private List<Domain> domains;
}
