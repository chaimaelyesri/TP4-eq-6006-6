const API_URL = 'http://127.0.0.1:8181'
const CRUISE_ID = 'JUPITER_MOONS_EXPLORATION_2085'
const ACCOUNT_USERNAME = 'emergencyShuttleE2eUser'

const createAccount = () => {
  cy.request({
    method: 'POST',
    url: `${API_URL}/accounts`,
    body: { username: ACCOUNT_USERNAME, homePlanetName: 'Terre' },
    failOnStatusCode: false,
  })
}

const createBooking = (travelerCount: number) => {
  const travelers = Array.from({ length: travelerCount }, (_, index) => ({
    name: `Traveler ${index + 1}`,
    category: 'ADULT',
  }))

  return cy.request({
    method: 'POST',
    url: `${API_URL}/cruises/${CRUISE_ID}/bookings`,
    body: {
      cabinType: 'STANDARD',
      bookingDateTime: '2084-01-01T12:00',
      accountUsername: ACCOUNT_USERNAME,
      travelers,
    },
  })
}

const fetchManifest = () => {
  cy.get('[data-cy="fetch-emergency-shuttles-manifest"]').click()
}

describe('Emergency shuttles manifest', () => {
  beforeEach(() => {
    createAccount()
    cy.visit('/')
  })

  it('does not display the manifest details before the manifest is fetched', () => {
    cy.get('#manifest-details').should('not.exist')
  })

  it('displays the shuttles with the travelers and a total cost after a booking', () => {
    createBooking(3).then(() => {
      fetchManifest()

      cy.get('#manifest-details').should('be.visible')
      cy.get('[data-cy="emergency-shuttle"]').should('have.length.at.least', 1)
      cy.get('[data-cy="emergency-shuttle"]').first().should('contain.text', 'RESCUE_SHIP')
      cy.get('[data-cy="total-cost"]')
        .invoke('text')
        .then((text) => {
          expect(Number(text)).to.be.greaterThan(0)
        })
      cy.get('#fetch-manifest-button').should('not.have.class', 'red-button')
    })
  })
})
