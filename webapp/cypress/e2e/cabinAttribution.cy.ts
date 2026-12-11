const API_URL = 'http://127.0.0.1:8181'
const CRUISE_ID = 'JUPITER_MOONS_EXPLORATION_2085'
const ACCOUNT_USERNAME = 'cabinAttributionE2eUser'

const createAccount = () => {
  cy.request({
    method: 'POST',
    url: `${API_URL}/accounts`,
    body: { username: ACCOUNT_USERNAME, homePlanetName: 'Terre' },
    failOnStatusCode: false,
  })
}

const createBooking = (cabinType: string, bookingDateTime: string, travelerCount: number) => {
  const travelers = Array.from({ length: travelerCount }, (_, index) => ({
    name: `Traveler ${index + 1}`,
    category: 'ADULT',
  }))

  return cy
    .request({
      method: 'POST',
      url: `${API_URL}/cruises/${CRUISE_ID}/bookings`,
      body: { cabinType, bookingDateTime, accountUsername: ACCOUNT_USERNAME, travelers },
    })
    .then((response) => (response.headers['location'] as string).split('bookings/')[1])
}

const fetchCabinAttributions = (criteria: string) => {
  cy.get('[data-cy="cabin-attribution-criteria"]').select(criteria)
  cy.get('[data-cy="fetch-cabin-attribution"]').click()
}

const rowOfBooking = (bookingId: string) =>
  cy.contains('[data-cy="cabin-attribution-details"]', bookingId)

describe('Cabin attribution', () => {
  beforeEach(() => {
    createAccount()
    cy.visit('/')
  })

  it('does not display a table before cabin attributions are fetched', () => {
    cy.get('[data-cy="cabin-attribution-table"]').should('not.exist')
  })

  it('displays the attributed cabin of a booking with its category', () => {
    createBooking('DELUXE', '2084-01-01T12:00', 1).then((bookingId) => {
      fetchCabinAttributions('bookingDateTime')

      cy.get('[data-cy="cabin-attribution-table"]').should('be.visible')
      rowOfBooking(bookingId).find('.cabin-category-item').should('have.text', 'DELUXE')
      rowOfBooking(bookingId).find('.cabin-id-item').invoke('text').should('match', /^[K-Q]\d+$/)
    })
  })

  it('attributes cabins to bookings with more travelers first when criteria is travelers', () => {
    createBooking('STANDARD', '2084-01-01T12:00', 1).then((smallBookingId) => {
      createBooking('STANDARD', '2084-01-02T12:00', 6).then((bigBookingId) => {
        fetchCabinAttributions('travelers')

        cy.get('[data-cy="cabin-attribution-details"]').then((rows) => {
          const bookingIds = [...rows].map((row) => row.querySelector('.cabin-bookingId-item')?.textContent)
          expect(bookingIds.indexOf(bigBookingId)).to.be.greaterThan(-1)
          expect(bookingIds.indexOf(bigBookingId)).to.be.lessThan(bookingIds.indexOf(smallBookingId))
        })
      })
    })
  })

  it('attributes cabins to earliest bookings first when criteria is bookingDateTime', () => {
    createBooking('STANDARD', '2084-01-02T12:00', 6).then((laterBookingId) => {
      createBooking('STANDARD', '2000-01-01T12:00', 1).then((earlierBookingId) => {
        fetchCabinAttributions('bookingDateTime')

        cy.get('[data-cy="cabin-attribution-details"]').then((rows) => {
          const bookingIds = [...rows].map((row) => row.querySelector('.cabin-bookingId-item')?.textContent)
          expect(bookingIds.indexOf(earlierBookingId)).to.be.greaterThan(-1)
          expect(bookingIds.indexOf(earlierBookingId)).to.be.lessThan(bookingIds.indexOf(laterBookingId))
        })
      })
    })
  })
})
