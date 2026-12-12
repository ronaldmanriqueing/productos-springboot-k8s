output "acr_login_server" {
  description = "Servidor del registro de contenedores"
  value       = azurerm_container_registry.acr.login_server
}

output "aks_nombre" {
  description = "Nombre del clúster AKS"
  value       = azurerm_kubernetes_cluster.aks.name
}

output "comando_credenciales" {
  description = "Comando para conectar kubectl al clúster"
  value       = "az aks get-credentials -g ${azurerm_resource_group.rg.name} -n ${azurerm_kubernetes_cluster.aks.name}"
}
