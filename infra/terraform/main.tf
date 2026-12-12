resource "azurerm_resource_group" "rg" {
  name     = "rg-${var.prefijo}"
  location = var.ubicacion
}

# Registro privado de imágenes Docker
resource "azurerm_container_registry" "acr" {
  name                = "acr${var.prefijo}${substr(md5(azurerm_resource_group.rg.id), 0, 6)}"
  resource_group_name = azurerm_resource_group.rg.name
  location            = azurerm_resource_group.rg.location
  sku                 = "Basic"
  admin_enabled       = false
}

# Clúster de Kubernetes administrado
resource "azurerm_kubernetes_cluster" "aks" {
  name                = "aks-${var.prefijo}"
  location            = azurerm_resource_group.rg.location
  resource_group_name = azurerm_resource_group.rg.name
  dns_prefix          = var.prefijo

  default_node_pool {
    name       = "sistema"
    node_count = var.nodos
    vm_size    = var.tamano_nodo
  }

  identity {
    type = "SystemAssigned"
  }

  network_profile {
    network_plugin = "azure"
  }
}

# Permite que AKS descargue imágenes del ACR sin credenciales
resource "azurerm_role_assignment" "aks_acr_pull" {
  principal_id                     = azurerm_kubernetes_cluster.aks.kubelet_identity[0].object_id
  role_definition_name             = "AcrPull"
  scope                            = azurerm_container_registry.acr.id
  skip_service_principal_aad_check = true
}
