package uk.gov.cshr.client;

import org.springframework.http.RequestEntity;
import org.springframework.web.util.UriComponentsBuilder;
import uk.gov.cshr.client.model.PagedResponse;

import java.util.List;

public interface IHttpClient {
    <T, R> T executeRequest(RequestEntity<R> request, Class<T> responseClass);

    <T, R extends PagedResponse<T>, B> List<T> postPaginatedRequest(Class<R> pagedResponseClass, UriComponentsBuilder url, Integer maxPageSize, B body);
    
    <T, R extends PagedResponse<T>> List<T> getPaginatedRequest(Class<R> pagedResponseClass, UriComponentsBuilder url, Integer maxPageSize);

}
