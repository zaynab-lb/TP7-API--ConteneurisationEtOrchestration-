package dcc.etudiant_service.FeignClient;


import dcc.etudiant_service.DTO.Filiere;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;

@FeignClient(
        name = "Filiere-Service",
        url = "http://localhost:8081/v1/filieres" // URL de  microservice filiere
)
public interface FiliereClient {

    @GetMapping("/{id}")
    @CircuitBreaker(name="Filiere_Service", fallbackMethod = "Filiere_FallbackMethode")
    //@TimeLimiter(name="Filiere_Service", fallbackMethod = "Filiere_FallbackMethode")
    public Filiere getFiliereById(@PathVariable("id") Integer id);

    @GetMapping()
    @Retry(name="Filiere_Service", fallbackMethod = "AllFilieres_FallbackMethode")
    @RateLimiter(name="Filiere_Service", fallbackMethod = "AllFilieres_FallbackMethode")
    @Bulkhead(name="Filiere_Service", fallbackMethod = "AllFilieres_FallbackMethode")
    @Cacheable(value = "filiere-cache", key = "#id")
    public List<Filiere> getFilieres();

    default Filiere Filiere_FallbackMethode(Integer id, Exception e)
    {
        return new Filiere(id, "not existe", "not existe");
    }


    default List<Filiere> AllFilieres_FallbackMethode(Exception e)
    {
        return new ArrayList<>();

    }
}
