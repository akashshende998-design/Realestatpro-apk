package com.example.data.local.model

enum class PropertyType(val displayName: String) {
  RESIDENTIAL("Residential"),
  APARTMENT("Apartment"),
  VILLA("Villa"),
  COMMERCIAL("Commercial"),
  LAND("Land"),
}

enum class ListingType(val displayName: String) {
  SALE("For Sale"),
  RENT("For Rent"),
}

enum class PropertyStatus(val displayName: String) {
  AVAILABLE("Available"),
  UNDER_OFFER("Under Offer"),
  SOLD("Sold"),
  RENTED("Rented"),
}

enum class ClientType(val displayName: String) {
  BUYER("Buyer"),
  SELLER("Seller"),
  TENANT("Tenant"),
  LANDLORD("Landlord"),
  INVESTOR("Investor"),
}

enum class DealType(val displayName: String) {
  BUY("Buy"),
  SELL("Sell"),
  RENT("Rent"),
}

enum class DealStage(val displayName: String) {
  LEAD("Lead"),
  SITE_VISIT("Site Visit"),
  NEGOTIATION("Negotiation"),
  CONTRACT("Contract"),
  CLOSED_WON("Closed Won"),
  CLOSED_LOST("Closed Lost"),
}
