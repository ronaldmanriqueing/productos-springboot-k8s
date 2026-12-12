variable "subscription_id" {
  description = "ID de la suscripción de Azure"
  type        = string
}

variable "prefijo" {
  description = "Prefijo para nombrar los recursos"
  type        = string
  default     = "productos"
}

variable "ubicacion" {
  description = "Región de Azure"
  type        = string
  default     = "eastus2"
}

variable "nodos" {
  description = "Cantidad de nodos del clúster AKS"
  type        = number
  default     = 2
}

variable "tamano_nodo" {
  description = "Tamaño de las máquinas virtuales de los nodos"
  type        = string
  default     = "Standard_B2s"
}
