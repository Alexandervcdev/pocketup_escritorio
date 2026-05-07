package Network;

import Model.CategoriaDto;
import Model.ConfiguracionDto;
import Model.DashboardStatsResponse;
import Model.UsuarioResponse;
import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface ApiService {

    @GET("api/admin/dashboard-stats")
    Call<DashboardStatsResponse> obtenerEstadisticas();

    @GET("api/admin/usuarios")
    Call<java.util.List<UsuarioResponse>> obtenerUsuarios();

    @PUT("api/admin/usuarios/{id}/toggle-estado")
    Call<java.util.Map<String, String>> alternarEstadoUsuario(@retrofit2.http.Path("id") Long id);

    @DELETE("api/admin/usuarios/{id}")
    Call<Void> eliminarUsuario(@retrofit2.http.Path("id") Long id);

    //Panel de xp y nivel
    @GET("api/admin/configuracion")
    Call<ConfiguracionDto> obtenerConfiguracion();

    @PUT("api/admin/configuracion")
    Call<ConfiguracionDto> guardarConfiguracion(@retrofit2.http.Body ConfiguracionDto config);

    //categorias
    @GET("api/admin/categorias-base")
    Call<java.util.List<CategoriaDto>> obtenerCategoriasBase();

    @POST("api/admin/categorias-base")
    Call<java.util.Map<String, String>> crearCategoriaBase(@retrofit2.http.Body CategoriaDto nuevaCategoria);
}